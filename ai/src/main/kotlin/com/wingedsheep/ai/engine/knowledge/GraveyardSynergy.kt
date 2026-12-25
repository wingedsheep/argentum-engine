package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import java.lang.reflect.Modifier
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap

/**
 * Whether a player's cards **use their own graveyard** — the question behind every "target player
 * mills N" and "exile target card from a graveyard" answer.
 *
 * The board evaluator has no library or graveyard term, so a mill aimed at either player scores the
 * same and the simulation alone can't choose. Milling the opponent is the default; milling yourself
 * is a real play when your deck turns graveyard cards into value. This reads that structurally, per
 * card definition, with no per-card table.
 *
 * ## What counts as a graveyard payoff
 *
 * A card is a payoff when anything in its definition (every face, back face and keyword ability)
 *
 *  - carries a keyword that is cast or activated from, or feeds on, the graveyard — flashback,
 *    escape, delve, dredge, disturb, embalm, unearth, harmonize, mayhem, aftermath;
 *  - has an ability that works from the graveyard (`activateFromZone`, a trigger's `activeZones`,
 *    a state trigger's `activeZone`), or triggers on casting a spell from a graveyard or
 *    activating an ability of a card in one;
 *  - moves cards out of a graveyard (`fromZone` / `fromZones` — recursion, cast-from-graveyard
 *    permissions);
 *  - counts or reads **your** graveyard — any object holding `zone = GRAVEYARD` beside
 *    `player = You` (`DynamicAmount.AggregateZone(You, GRAVEYARD)` for threshold-style counts, the
 *    distinct-type aggregation behind delirium, a gather from your graveyard). A "search your
 *    library and/or graveyard" choice is a tutor, not a payoff;
 *  - puts the cards of **every** graveyard, yours included, onto the battlefield (Living End);
 *  - spends cards from **your** graveyard as a cost (`CostAtom.ExileFrom(GRAVEYARD)`, or the
 *    variable-count `AbilityCost.ExileXFromGraveyard`);
 *  - targets a card only **your** graveyard holds (a `TargetFilter` in the graveyard owned or
 *    controlled by you), however the effect then moves it.
 *
 * The walk is reflective over the SDK's pure-data definition graph, so a new effect, amount or
 * keyword ability that names those fields is recognized without touching this file. A false
 * positive (a graveyard *hate* card that exiles `fromZone = GRAVEYARD`) costs little: a deck is
 * only read as a graveyard deck past [MIN_PAYOFFS] payoff cards.
 *
 * Results are memoized per card name, like [CardIntentAnalyzer].
 */
object GraveyardSynergy {

    /** Payoff cards a player must own before their graveyard is treated as a resource. */
    const val MIN_PAYOFFS = 4

    private val GRAVEYARD_KEYWORDS: Set<Keyword> = setOf(
        Keyword.FLASHBACK, Keyword.ESCAPE, Keyword.DELVE, Keyword.DREDGE, Keyword.DISTURB,
        Keyword.EMBALM, Keyword.ETERNALIZE, Keyword.UNEARTH, Keyword.HARMONIZE, Keyword.MAYHEM, Keyword.AFTERMATH,
    )

    private val ZONE_FIELDS = setOf("activateFromZone", "activeZone", "fromZone", "sourceZone", "copyFromZone")
    private val ZONE_SET_FIELDS = setOf("activeZones", "fromZones")
    private val OWN_ZONE_FIELDS = setOf("zone", "zones")

    private val cache = ConcurrentHashMap<String, Boolean>()

    /** A reason to keep this card in the graveyard itself, when choosing what to exile as a cost. */
    internal fun worksFromGraveyard(card: CardDefinition): Boolean =
        card.staticAbilities.any {
            it is ZoneScopedStaticAbility && Zone.GRAVEYARD in it.activeZones ||
                it is MayCastSelfFromZones && Zone.GRAVEYARD in it.zones
        } || card.activatedAbilities.any { it.activateFromZone == Zone.GRAVEYARD } ||
            card.triggeredAbilities.any { Zone.GRAVEYARD in it.activeZones } ||
            card.keywordAbilities.any { it.keyword != Keyword.DELVE && it.keyword in GRAVEYARD_KEYWORDS } ||
            card.keywords.any { it != Keyword.DELVE && it in GRAVEYARD_KEYWORDS }

    /** Whether [card] gets value from cards in its owner's graveyard. */
    fun isPayoff(card: CardDefinition): Boolean = cache.getOrPut(card.name) { Walk().visit(card) }

    /**
     * How many of [player]'s nonland cards — library, hand, graveyard and battlefield, i.e. the
     * deck as its owner knows it — are graveyard payoffs.
     */
    fun payoffCount(state: GameState, player: EntityId, registry: CardRegistry): Int {
        var count = 0
        for (zone in OWNED_ZONES) {
            for (id in state.getZone(player, zone)) {
                val card = state.getEntity(id)?.get<CardComponent>() ?: continue
                if (card.typeLine.isLand) continue
                if (zone == Zone.BATTLEFIELD && card.ownerId != null && card.ownerId != player) continue
                val definition = registry.getCard(card.cardDefinitionId) ?: continue
                if (isPayoff(definition)) count++
            }
        }
        return count
    }

    /** Whether [player]'s deck uses its graveyard enough that filling it is worth something. */
    fun benefitsFromGraveyard(state: GameState, player: EntityId, registry: CardRegistry): Boolean =
        payoffCount(state, player, registry) >= MIN_PAYOFFS

    private val OWNED_ZONES = listOf(Zone.LIBRARY, Zone.HAND, Zone.GRAVEYARD, Zone.BATTLEFIELD)

    /** One reflective walk over a definition graph, stopping at the first payoff signal. */
    private class Walk {
        private val seen = IdentityHashMap<Any, Unit>()

        /** Inside a dies trigger, where the triggering entity is the card that just died. */
        private var returnsTheDeadCard = false

        fun visit(node: Any?): Boolean {
            if (node == null || node is String || node is Number || node is Boolean || node is Char) return false
            if (node is Keyword) return node in GRAVEYARD_KEYWORDS
            if (node is Enum<*>) return false
            if (seen.put(node, Unit) != null) return false
            if (node is KeywordAbility && node.keyword in GRAVEYARD_KEYWORDS) return true
            // A filter looking for flashback cards doesn't itself use a stocked graveyard.
            if (node is CardPredicate.HasKeyword) return false
            // Each player's own step includes ours. More cards in our graveyard buy more untaps.
            if (node is com.wingedsheep.sdk.scripting.TriggeredAbility &&
                (node.trigger as? EventPattern.StepEvent)?.player == Player.Each
            ) {
                val pick = EffectWalker.untapSelection(EffectWalker.leaves(node.effect))
                val count = (pick?.selection as? SelectionMode.ChooseExactly)?.count as? DynamicAmount.AggregateZone
                if (pick?.chooser == Chooser.TriggeringPlayer && count?.player == Player.TriggeringPlayer &&
                    count.zone == Zone.GRAVEYARD && count.aggregation == Aggregation.COUNT
                ) return true
            }
            // A standing cast-from-graveyard permission names no zone field: the zone is its type.
            if (node is com.wingedsheep.sdk.scripting.MayCastFromGraveyard) return true
            // "Whenever you cast a spell from your graveyard" (Secrets of the Dead, Neerdiv) cashes in
            // the flashback and escape cards a stocked graveyard holds.
            if (node is SpellCastPredicate.CastFromZone && node.zone == Zone.GRAVEYARD) return true
            // "Whenever you activate an ability of a card in your graveyard" (Neerdiv) does the same
            // for embalm, unearth and the other graveyard abilities.
            if (node is EventPattern.AbilityActivatedEvent && node.sourceFilter?.namesGraveyard() == true) return true
            // "Exile a creature card from your graveyard" as an activation or additional cost (Null
            // Caller, Scarred Vinebreeder): the atom's `zone` is the payer's own, with no `player` beside it.
            // A cost that may take any player's graveyard (Night Soil) is graveyard hate, not a payoff.
            if (node is CostAtom.ExileFrom) return node.zone == Zone.GRAVEYARD && !node.anyPlayersZone
            if (node is CostAtom.PutOnLibrary) return node.zone == Zone.GRAVEYARD
            // "Exile X / one or more creature cards from your graveyard" (Corpseweft, Winter, Cursed
            // Rider, Necropolis Fiend): the variable-count twin, always the payer's own graveyard.
            if (node is com.wingedsheep.sdk.scripting.AbilityCost.ExileXFromGraveyard) return true
            // A self-zone permission's price change ("if you pay {1} more to cast it for each other
            // creature card in your graveyard", Risen Executioner) taxes a stocked graveyard; it never
            // cashes one in, so the permission is read without it.
            if (node is com.wingedsheep.sdk.scripting.MayCastSelfFromZones && node.costModification != null) {
                return visitFields(node.copy(costModification = null))
            }
            // "The number of creature cards in all graveyards" (Lhurgoyf, Nighthowler, Cruel Somnophage)
            // grows with our own graveyard as much as anyone's; the `player = You` count is read by the
            // zone-field walk below.
            if (node is DynamicAmount.AggregateZone && node.aggregation == Aggregation.COUNT &&
                node.zone == Zone.GRAVEYARD && node.player == Player.Each
            ) return true
            // "When this is put into a graveyard from anywhere" (Emrakul, the Aeons Torn, Kozilek,
            // Butcher of Truth) functions from the graveyard only to see the card arrive there: it
            // uses no card waiting in it. The effect it fires is still read below.
            if (node is com.wingedsheep.sdk.scripting.TriggeredAbility && node.activeZones == setOf(Zone.GRAVEYARD) &&
                node.binding == com.wingedsheep.sdk.scripting.TriggerBinding.SELF &&
                (node.trigger as? EventPattern.ZoneChangeEvent)?.to == Zone.GRAVEYARD
            ) {
                return visitFields(node.copy(activeZones = setOf(Zone.BATTLEFIELD)))
            }
            // "Whenever a creature an opponent controls dies, … return that card to the battlefield"
            // (Lim-Dûl the Necromancer): the death supplies the very card that comes back, so a
            // stocked graveyard adds nothing. A trigger watching cards arrive from anywhere is
            // still read: a mill feeds it.
            if (node is com.wingedsheep.sdk.scripting.TriggeredAbility && !returnsTheDeadCard &&
                (node.trigger as? EventPattern.ZoneChangeEvent)?.let {
                    it.from == Zone.BATTLEFIELD && it.to == Zone.GRAVEYARD
                } == true
            ) {
                returnsTheDeadCard = true
                return visitFields(node).also { returnsTheDeadCard = false }
            }
            if (returnsTheDeadCard && node is MoveToZoneEffect && node.target == EffectTarget.TriggeringEntity &&
                node.fromZone == Zone.GRAVEYARD
            ) return false
            // "Shuffle your graveyard into your library" (Feldon's Cane, the Eldrazi titans'
            // trigger): a refill that staves off decking, not a graveyard put to use — whatever
            // else the same composite does is still read.
            if (node is com.wingedsheep.sdk.scripting.effects.CompositeEffect) {
                // Grave Consequences charges life for the graveyard. Only later effects can reward it.
                if (EffectWalker.exileBeforeGraveyardLoss(node) != null) return node.effects.drop(3).any(::visit)
                // "Each player puts all creature cards from their graveyard onto the battlefield"
                // (Living End, Twilight's Call): ours come back too, so a stocked graveyard pays.
                if (CardIntentAnalyzer.returnsEveryGraveyard(node.effects)) return true
                val refilled = CardIntentAnalyzer.refilledOwnGraveyards(node.effects)
                if (refilled.isNotEmpty()) {
                    return visitFields(node.copy(effects = node.effects.filterNot {
                        (it is GatherCardsEffect && it.storeAs in refilled) ||
                            (it is com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect && it.from in refilled)
                    }))
                }
            }
            // A destination fills a graveyard; it never consumes that resource.
            if (node is com.wingedsheep.sdk.scripting.effects.CardDestination) return false
            if (node is ChooseActionEffect && isTutorWithGraveyardFallback(node)) return false
            // "When this Aura is put into a graveyard from the battlefield, return it to its owner's
            // hand" (Glistening Oil): the card only brings itself back, so no other card in the
            // graveyard is used. An ability it can use from there (Reassembling Skeleton) is still read
            // off the ability's own zone.
            if (node is MoveToZoneEffect && node.target == EffectTarget.Self && node.fromZone == Zone.GRAVEYARD) return false
            // A target only our own graveyard can fill — "exile up to one target nonland card of each
            // card type from your graveyard … cast the copies" (Uldaros Theorix), "exile X target
            // creature cards from your graveyard" (Hour of Eternity) — names a graveyard card to use.
            // A pipeline then moves it by collection, so no `fromZone` says where it came from.
            if (node is TargetFilter && node.zone == Zone.GRAVEYARD && TargetPolarityAnalyzer.ownGraveyardOnly(node)) return true
            return when (node) {
                is Collection<*> -> node.any(::visit)
                is Map<*, *> -> node.keys.any(::visit) || node.values.any(::visit)
                is Array<*> -> node.any(::visit)
                else -> if (node.javaClass.name.startsWith(SDK_PACKAGE)) visitFields(node) else false
            }
        }

        private fun visitFields(node: Any): Boolean {
            val fields = fieldsOf(node.javaClass)
            val values = fields.associate { it.name to runCatching { it.get(node) }.getOrNull() }
            for ((name, value) in values) {
                when (name) {
                    // A cost's zone is a `CostZone`: "exile any number of creature cards from your
                    // graveyard" (Gorex, the Tombshell), "exile X cards from your graveyard".
                    in ZONE_FIELDS -> if (value == Zone.GRAVEYARD || value == CostZone.GRAVEYARD) return true
                    in ZONE_SET_FIELDS -> if (value is Collection<*> && Zone.GRAVEYARD in value) return true
                    in OWN_ZONE_FIELDS -> {
                        val graveyard = value == Zone.GRAVEYARD || (value is Collection<*> && Zone.GRAVEYARD in value)
                        if (graveyard && values["player"] == Player.You) return true
                    }
                }
            }
            return values.values.any(::visit)
        }
    }

    /** The filter is "a card in a graveyard" — [StatePredicate.InZone] on it or on any of its alternatives. */
    private fun GameObjectFilter.namesGraveyard(): Boolean =
        statePredicates.any { it is StatePredicate.InZone && it.zone == Zone.GRAVEYARD } || anyOf.any { it.namesGraveyard() }

    /**
     * "Search your library and/or graveyard for a card named …" (Vraska's Scorn,
     * `Patterns.Library.searchLibraryAndOrGraveyard`): a choice between searches of our own zones,
     * one of which reaches the library. That is a tutor whose graveyard is only where the card may
     * have ended up, not a use of the graveyard as a resource.
     */
    private fun isTutorWithGraveyardFallback(choice: ChooseActionEffect): Boolean {
        val sources = choice.choices.flatMap { option ->
            EffectWalker.leaves(option.effect).filterIsInstance<GatherCardsEffect>().map { it.source }
        }
        if (sources.isEmpty()) return false
        val searches = sources.map { it as? CardSource.FromMultipleZones ?: return false }
        return searches.all { it.player == Player.You } && searches.any { Zone.LIBRARY in it.zones }
    }

    internal const val SDK_PACKAGE = "com.wingedsheep.sdk."

    private val fieldCache = ConcurrentHashMap<Class<*>, List<java.lang.reflect.Field>>()

    /** The instance fields of an SDK data class and its SDK superclasses, made readable — shared with [CardAsks]. */
    internal fun fieldsOf(type: Class<*>): List<java.lang.reflect.Field> = fieldCache.getOrPut(type) {
        generateSequence(type) { it.superclass }
            .takeWhile { it.name.startsWith(SDK_PACKAGE) }
            .flatMap { it.declaredFields.asSequence() }
            .filter { !Modifier.isStatic(it.modifiers) && !it.isSynthetic }
            .filter { runCatching { it.isAccessible = true }.isSuccess }
            .toList()
    }
}
