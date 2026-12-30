package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.PermanentTypeEnteredBattlefieldThisTurn
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield
import com.wingedsheep.sdk.scripting.FreeCyclingCosts
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.TapCostDirection
import com.wingedsheep.sdk.scripting.effects.AttachTargetEquipmentToCreatureEffect
import com.wingedsheep.sdk.scripting.effects.CanAttackDespiteDefenderThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import java.util.IdentityHashMap

/**
 * A kind of card a payoff asks the rest of the deck for, as the filter it is written with — the
 * "noncreature spell" Monastery Mentor watches, the "artifact spells" Etherium Sculptor discounts,
 * the "creature with power 4 or greater" a ferocious trigger wants — and how many such cards make it
 * fully fed ([wanted]).
 *
 * [alongside] are further kinds wanted *together* with [filter]: "if you control an Urza's Mine and an
 * Urza's Power-Plant" does nothing until both are there. Each kind fills an equal part of the ask.
 */
data class CardAsk(
    val filter: GameObjectFilter,
    val wanted: Double,
    val alongside: List<GameObjectFilter> = emptyList(),
) {
    /** Every kind of card this asks for, all of them wanted. */
    val kinds: List<GameObjectFilter> get() = listOf(filter) + alongside

    /** Asks only for kinds of land ([PrintedFilter.namesLandKind]). */
    val namesLandKinds: Boolean get() = kinds.all(PrintedFilter::namesLandKind)

    val description: String get() = kinds.joinToString(" and ") { it.description }
}

/**
 * Reads the [CardAsk]s off a card's structure. Where [SynergyAxes] knows a fixed set of resources,
 * this takes the payoff's own filter and leaves the matching to [PrintedFilter], so every variant
 * the SDK can write — a card type, a colour, a mana value, a printed power, a keyword, any union
 * of them — is read the same way, with no list of shapes to keep.
 *
 * It looks where a card cashes in its own deck's cards:
 *
 *  - **triggers** on another object — "whenever you cast a [filter] spell" (prowess is "noncreature
 *    spell"), "whenever a [filter] you control enters / dies / attacks";
 *  - **group statics** that help your permanents — "[filter]s you control get +1/+1", "…have
 *    flying", "…have '{T}: …'" — which pay per body, so they want [DeckSynergy.TRIBE_MEMBERS_WANTED];
 *  - **spell statics** — "[filter] spells you cast cost {1} less", "…have flash";
 *  - **sacrifice costs** of activated abilities — "Sacrifice an enchantment: …" (Auratog);
 *  - **counts of your own permanents** anywhere in the card — "loses life equal to the number of
 *    artifacts you control", "+1/+1 for each Equipment you control" — and the permanents that pay
 *    for a spell: improvise (printed, or granted to your spells) and affinity ask for artifacts.
 *
 *  - **lands a mana ability needs or counts** — "If you control an Urza's Mine and an Urza's
 *    Power-Plant, add {C}{C}{C} instead" asks for both ([CardAsk.alongside]), and "add {C} for each
 *    Locus on the battlefield" for ours.
 *
 * Not read: effects and targets ("destroy target artifact" asks the *opponent* for artifacts),
 * anything scoped to an opponent's objects, a shrinking static ("all creatures get -1/-1"), a
 * filter every plain creature or spell matches ([PrintedFilter.isNarrow]: that is just "a deck"),
 * one only a game can answer ("the chosen colour"), token artifact types (Treasure, Clue — no
 * printed card is one), and creature types — [CreatureTypeSynergy] reads those, changelings and
 * token types included. A card that also asks for something every deck has (landfall's "land you
 * control", Shalai's "other creatures you control") asks for nothing: it is never short of fuel.
 */
internal object CardAsks {

    fun of(card: CardDefinition): List<CardAsk> {
        val asks = LinkedHashMap<GameObjectFilter, Double>()
        val landSets = LinkedHashSet<CardAsk>()
        var fedByAnyDeck = false
        // [broadFeedsAnyDeck] false: a broad filter is no ask, but doesn't mark the card fed by any
        // deck either — counting "creatures you control" beside Gonti's artifact trigger still
        // leaves that trigger hungry for artifacts.
        fun add(filter: GameObjectFilter?, wanted: Double, spells: Boolean, broadFeedsAnyDeck: Boolean = true) {
            if (filter == null || opponents(filter)) return
            // "Whenever an enchanted creature dies" is fed by the deck's Auras, not its creatures.
            attachmentAsk(filter)?.let { asks.merge(it, wanted, ::minOf); return }
            if (namesCreatureType(filter) || namesTokenType(filter)) return
            when (PrintedFilter.isNarrow(filter, spells)) {
                true -> asks.merge(filter, wanted, ::minOf)
                false -> if (broadFeedsAnyDeck) fedByAnyDeck = true
                null -> Unit
            }
        }
        fun addPayers(filter: GameObjectFilter?) =
            add(filter, DeckSynergy.FEEDERS_WANTED, spells = false, broadFeedsAnyDeck = false)
        for (script in scripts(card)) {
            for (ability in script.triggeredAbilities) {
                // "When this creature enters, if you control another colorless creature, …"
                // (Dominator Drone): the intervening "if" is met only by the deck's own permanents
                // of that kind — on a trigger about the card itself too.
                controlCheck(ability.interveningIf)?.let(::addPayers)
                if (ability.binding == TriggerBinding.SELF) continue
                triggerFilters(ability.trigger).forEach { (filter, spells) -> add(filter, DeckSynergy.FEEDERS_WANTED, spells) }
            }
            // "As long as you control a red or white permanent, …" (Battle Brawler, the Runemarks) is
            // switched on only by the deck's own permanents of that kind, like an intervening "if".
            script.staticAbilities.flatMap(::conditionsOf).forEach { controlCheck(it)?.let(::addPayers) }
            // "As long as enchanted creature is blue, it gets +1/+1 and has shroud" (Clout of the
            // Dominus, Edge of the Divinity, Helm of the Ghastlord): a buff switched on by the host's
            // colour or type pays off only on the deck's own creatures of that kind.
            script.staticAbilities.filter(::buffsHost).flatMap(::conditionsOf).forEach { hostCheck(it)?.let(::addPayers) }
            for (static in script.staticAbilities.flatMap(::unwrap)) {
                // A group static reaching only the permanent its source is attached to
                // (Warmonger's Chariot's "equipped creature with defender") pays off one host at a
                // time, so it is fed like a trigger rather than like a lord.
                groupFilter(static)?.let {
                    val hostOnly = StatePredicate.IsAttachedToBySource in it.statePredicates
                    add(it, if (hostOnly) DeckSynergy.FEEDERS_WANTED else DeckSynergy.TRIBE_MEMBERS_WANTED, spells = false)
                }
                spellFilter(static)?.let { add(it, DeckSynergy.FEEDERS_WANTED, spells = true) }
                // "Nonartifact spells you cast have improvise" (Inspiring Statuary) is paid for by
                // the artifacts you tap: those are what it asks for, not the spells.
                if (static is GrantKeywordToOwnSpells) {
                    addPayers(payersOf(static.keyword))
                    static.paidWithManaFrom?.let { addPayers(ofType(it)?.youControl()?.withManaAbility()) }
                }
                // "You may pay {0} rather than pay cycling costs" (New Perspectives) is fuelled
                // only by the deck's own cycling cards.
                if (static is FreeCyclingCosts) asks.merge(CYCLING, DeckSynergy.FEEDERS_WANTED, ::minOf)
                // "You may pay {0} rather than pay the echo cost for permanents you control"
                // (Thick-Skinned Goblin) is fuelled only by the deck's own echo permanents.
                if (static is com.wingedsheep.sdk.scripting.FreeKeywordCosts) {
                    asks.merge(GameObjectFilter.Any.withKeyword(static.keyword), DeckSynergy.FEEDERS_WANTED, ::minOf)
                }
                // "Each [filter] card in your hand has cycling {1}{U}" (Rhet-Tomb Mystic) is fuelled by
                // the deck's own cards of that kind; a creature type is [CreatureTypeSynergy]'s to read.
                if (static is GrantCyclingToCardsInHand && static.players != Player.EachOpponent) {
                    add(static.filter, DeckSynergy.FEEDERS_WANTED, spells = false)
                }
                // "As you cascade, you may put a land card from among the exiled cards onto the
                // battlefield tapped" (Averna, the Chaos Bloom) does something only when the deck's
                // own cascade cards cascade.
                if (static is CascadeMayPutOntoBattlefield) asks.merge(CASCADE, DeckSynergy.FEEDERS_WANTED, ::minOf)
            }
            for (replacement in script.replacementEffects.filter(DamageAmplifiers::reads)) {
                val event = replacement.appliesTo as EventPattern.DamageEvent
                add(event.source, DeckSynergy.FEEDERS_WANTED, spells = false)
            }
            // "Attach any number of Equipment you control to target creature you control" (Beatrix,
            // Loyal General), "attach target Equipment you control to …" (Halvar, Weapons Vendor): a
            // free equip is fuelled only by the deck's own Equipment. One that attaches what it just
            // stole (Stolen Uniform, Thieving Skydiver) cashes in the opponent's instead.
            // "Attach to it any number of Auras on the battlefield" (Bruna, Light of Alabaster) runs
            // through the same attach leaf, but its fuel is the deck's Auras — as is "attach target
            // Aura you control to target creature" (Aura Finesse), whose target filter names the kind.
            for (slot in EffectWalker.slots(script).filter { relocatesOwnEquipment(it.effect) }) {
                val fuel = if (CardIntentAnalyzer.attachesOnlyAuras(slot.effect, slot.targets)) AURAS else EQUIPMENT
                asks.merge(fuel, DeckSynergy.FEEDERS_WANTED, ::minOf)
            }
            // "Target creature with defender can attack this turn as though it didn't have defender"
            // (Assault Formation): the lift is worth something only on the deck's own defenders.
            for (slot in EffectWalker.slots(script)) {
                deepLeaves(slot.effect).filterIsInstance<CanAttackDespiteDefenderThisTurnEffect>().forEach { leaf ->
                    (targetRequirement(leaf.target, slot.targets) as? TargetObject)?.let { addPayers(it.filter.baseFilter) }
                }
            }
            script.activatedAbilities.filter { it.isManaAbility }.mapNotNullTo(landSets) { landSet(it.effect) }
            // An ability paid for by sacrificing a narrow kind of permanent — Auratog's
            // enchantment, Atog's artifact — is fuelled only by the deck's cards of that kind. A
            // broad sacrifice (a creature, a land) is a sac outlet, which [SynergyAxes] reads, and
            // must not mark the whole card as fed by any deck.
            // So is one paid for by tapping a narrow kind — Clock of Omens' "tap two untapped
            // artifacts you control": the deck's own artifacts are what keep it running.
            for (ability in script.activatedAbilities) {
                (sacrificeFilters(ability.cost) + tapFilters(ability.cost)).forEach { filter ->
                    if (!opponents(filter) && !namesCreatureType(filter) && !namesTokenType(filter) &&
                        PrintedFilter.isNarrow(filter, false) == true
                    ) {
                        asks.merge(filter, DeckSynergy.FEEDERS_WANTED, ::minOf)
                    }
                }
            }
        }
        if (Keyword.PROWESS in card.keywords) add(GameObjectFilter.Noncreature, DeckSynergy.FEEDERS_WANTED, spells = true)
        // Improvise and affinity for artifacts make the spell cheaper per artifact you control.
        card.keywords.forEach { addPayers(payersOf(it)) }
        card.keywordAbilities.filterIsInstance<KeywordAbility.Affinity>().forEach { addPayers(ofType(it.forType)?.youControl()) }
        // "Equal to the number of artifacts you control" (Tezzeret, Master of Metal): a count of
        // your own permanents of a kind is cashed in by the deck's cards of that kind.
        // So is a power or toughness defined by one — Vile Aggregate's "power is equal to the number
        // of colorless creatures you control" — which lives on the stats, not the script.
        ownPermanentCounts(scripts(card) + listOfNotNull(card.creatureStats)).forEach(::addPayers)
        // A card that also cashes in something every deck has — Shalai's "other creatures you
        // control have hexproof" beside its planeswalkers — is never short of fuel.
        if (fedByAnyDeck) return emptyList()
        return asks.map { (filter, wanted) -> CardAsk(filter, wanted) } + landSets
    }

    /** The kinds of land a mana ability's bonus needs all at once (the Urza lands), or null. */
    private fun landSet(effect: Effect): CardAsk? {
        val gate = (effect as? GatedEffect)?.gate as? Gate.WhenCondition ?: return null
        fun flatten(condition: Condition): List<Condition> =
            if (condition is AllConditions) condition.conditions.flatMap(::flatten) else listOf(condition)
        val kinds = flatten(gate.condition).map { controlCheck(it) ?: return null }
        return CardAsk(kinds.first(), DeckSynergy.FEEDERS_WANTED, kinds.drop(1)).takeIf { it.namesLandKinds }
    }

    /**
     * The kind of card that makes a permanent match [filter] when the filter asks for an attachment
     * or a counter rather than a printed trait: an enchanted creature needs an Aura on it, an
     * equipped one an Equipment, a levelled one level up. Hateful Eidolon's "whenever an enchanted
     * creature dies" reads every creature as printed-equal — a deck with no Aura never triggers it —
     * so the ask is for the Auras.
     *
     * [SynergyAxes] reads the same scope to keep such a trigger off the generic death axis.
     */
    internal fun attachmentAsk(filter: GameObjectFilter): GameObjectFilter? {
        // "Creatures you control that are enchanted or equipped" (Halvar, God of Battle) is fed by
        // either kind of attachment.
        fun flatten(state: StatePredicate): List<StatePredicate> =
            if (state is StatePredicate.Or) state.predicates.flatMap(::flatten) else listOf(state)
        val states = (filter.statePredicates + filter.anyOf.flatMap { it.statePredicates }).flatMap(::flatten)
        val enchanted = states.any { it == StatePredicate.IsEnchanted || it is StatePredicate.IsEnchantedByAura }
        val equipped = states.any { it == StatePredicate.IsEquipped }
        // "Each creature you control with a level counter on it" (Time of Heroes), "if you control a
        // creature with three or more level counters on it" (Champion's Drake): level counters are
        // put there by level up, so the deck's levelers are what such a filter is fed by.
        val levelled = states.any { it is StatePredicate.HasCounter && it.counterType == CounterType.LEVEL }
        return when {
            levelled -> LEVELERS
            enchanted && equipped -> AURAS or EQUIPMENT
            enchanted -> AURAS
            equipped -> EQUIPMENT
            else -> null
        }
    }

    /**
     * Whether a sacrifice cost over [filter] can only take permanents that aren't creatures —
     * "Sacrifice a land" (Hammer of Purphoros), "sacrifice a noncreature artifact", "sacrifice a
     * Food" (Gilded Goose). Such a cost is
     * no outlet for a death deck: what it eats doesn't die. (A land creature such as Dryad Arbor
     * is the rare exception; a static reading takes the printed filter at its word.)
     */
    internal fun sacrificesOnlyNoncreatures(filter: GameObjectFilter): Boolean {
        if (filter.anyOf.isNotEmpty()) return false
        val predicates = filter.cardPredicates
        return CardPredicate.IsCreature !in predicates &&
            (CardPredicate.IsNoncreature in predicates || CardPredicate.IsLand in predicates || predicates.any(::namesInertArtifacts))
    }

    /** "Food", "Clue or Treasure": usually a noncreature token. A Gingerbrute is the rare exception, as Dryad Arbor is above. */
    private fun namesInertArtifacts(predicate: CardPredicate): Boolean = when (predicate) {
        is CardPredicate.HasSubtype -> predicate.subtype.value in INERT_ARTIFACT_TYPES
        is CardPredicate.HasAnyOfSubtypes ->
            predicate.subtypes.isNotEmpty() && predicate.subtypes.all { it.value in INERT_ARTIFACT_TYPES }
        else -> false
    }

    /** Every artifact type but the ones crewing or stationing turns into creatures. */
    private val INERT_ARTIFACT_TYPES: Set<String> = Subtype.ALL_ARTIFACT_TYPES - setOf("Vehicle", "Spacecraft")

    /** Whether [atom] sacrifices something that can be a creature — a cost a death deck can feed. */
    internal fun sacrificesCreatures(atom: CostAtom): Boolean =
        atom is CostAtom.Sacrifice && !sacrificesOnlyNoncreatures(atom.filter)

    /** The permanents you tap to pay for a spell with [keyword]: improvise's artifacts. */
    private fun payersOf(keyword: Keyword): GameObjectFilter? =
        if (keyword == Keyword.IMPROVISE) GameObjectFilter.Artifact.youControl() else null

    private fun ofType(type: CardType): GameObjectFilter? = when (type) {
        CardType.ARTIFACT -> GameObjectFilter.Artifact
        CardType.ENCHANTMENT -> GameObjectFilter.Enchantment
        CardType.CREATURE -> GameObjectFilter.Creature
        CardType.LAND -> GameObjectFilter.Land
        CardType.PLANESWALKER -> GameObjectFilter.Planeswalker
        else -> null
    }

    /** "As long as enchanted / equipped creature is [filter]", as "<filter> you control". */
    private fun hostCheck(condition: Condition): GameObjectFilter? =
        (condition as? EntityMatches)
            ?.takeIf {
                it.entity is EffectTarget.EnchantedPermanent || it.entity is EffectTarget.EnchantedCreature ||
                    it.entity is EffectTarget.EquippedCreature
            }
            ?.filter?.takeIf { it.controllerPredicate == null }?.youControl()

    /** Whether [ability] is a conditional bonus to its host — a positive stat change on it. */
    private fun buffsHost(ability: StaticAbility): Boolean =
        ability is ConditionalStaticAbility &&
            unwrap(ability).any { it is ModifyStats && it.powerBonus + it.toughnessBonus > 0 }

    /** "If you control a [filter]" ([Exists] on your battlefield, not negated), as "<filter> you control". */
    private fun controlCheck(condition: Condition?): GameObjectFilter? =
        (condition as? Exists)
            ?.takeIf { it.player == Player.You && it.zone == Zone.BATTLEFIELD && !it.negate }
            ?.filter?.takeIf { it.controllerPredicate == null }?.youControl()

    /**
     * The kinds of permanent [roots] (a card's scripts and stats) count among yours — a [DynamicAmount.AggregateBattlefield]
     * count over [Player.You], or a
     * [PermanentTypeEnteredBattlefieldThisTurn] check on your own — each as "<filter> you
     * control". Walked reflectively, like [GraveyardSynergy], so an amount is found wherever an
     * effect, cost, condition or static holds it.
     */
    private fun ownPermanentCounts(roots: List<Any>): List<GameObjectFilter> {
        val found = LinkedHashSet<GameObjectFilter>()
        val seen = IdentityHashMap<Any, Unit>()
        fun visit(node: Any?) {
            if (node == null || node is String || node is Number || node is Boolean || node is Enum<*>) return
            if (seen.put(node, Unit) != null) return
            if (readsFromRestrictedSeat(node)) return
            when (node) {
                is DynamicAmount.AggregateBattlefield ->
                    if (node.aggregation == Aggregation.COUNT && node.counterType == null) {
                        if (node.player == Player.You) {
                            node.filter.takeIf { it.controllerPredicate == null }?.let { found += it.youControl() }
                        }
                        // "For each Locus on the battlefield" (Cloudpost) counts ours too, and "for each
                        // Gate you control" may carry its controller on the filter (Gatebreaker Ram).
                        if (countsOurs(node) && PrintedFilter.namesLandKind(node.filter)) found += node.filter.youControl()
                    }
                // "If a planeswalker entered the battlefield under your control this turn" (Oath of
                // Chandra, Oath of Liliana): paid off only by the deck's own permanents of that type.
                is PermanentTypeEnteredBattlefieldThisTurn ->
                    if (node.player == Player.You) ofType(node.cardType)?.let { found += it.youControl() }
                else -> Unit
            }
            when (node) {
                is Collection<*> -> node.forEach(::visit)
                is Map<*, *> -> { node.keys.forEach(::visit); node.values.forEach(::visit) }
                is Array<*> -> node.forEach(::visit)
                else -> if (node.javaClass.name.startsWith(GraveyardSynergy.SDK_PACKAGE)) {
                    GraveyardSynergy.fieldsOf(node.javaClass).forEach { visit(runCatching { it.get(node) }.getOrNull()) }
                }
            }
        }
        roots.forEach(::visit)
        return found.toList()
    }

    private fun countsOurs(count: DynamicAmount.AggregateBattlefield): Boolean = when (count.player) {
        Player.You -> count.filter.controllerPredicate.let { it == null || it == ControllerPredicate.ControlledByYou }
        Player.Each -> count.filter.controllerPredicate == null
        else -> false
    }

    /**
     * A prohibition whose condition is read from the *restricted player's* seat
     * (`conditionFromCaster`): its `Player.You` is that opponent, not us, so a count inside it
     * (Ward of Bones's "each opponent who controls more creatures than you") is no ask of our deck.
     * Shared with [SynergyAxes]' reflective walks.
     */
    fun readsFromRestrictedSeat(node: Any): Boolean = when (node) {
        is PlayersCantCastSpells -> node.conditionFromCaster
        is PlayersCantPlayLands -> node.conditionFromCaster
        else -> false
    }

    private val AURAS: GameObjectFilter = GameObjectFilter.Enchantment.withSubtype(Subtype.AURA.value)
    private val EQUIPMENT: GameObjectFilter = GameObjectFilter.Artifact.withSubtype("Equipment")
    private val CYCLING: GameObjectFilter = GameObjectFilter.Any.withCycling()
    private val CASCADE: GameObjectFilter = GameObjectFilter.Any.withKeyword(Keyword.CASCADE)
    private val LEVELERS: GameObjectFilter = GameObjectFilter.Creature.withKeyword(Keyword.LEVEL_UP)

    private fun scripts(card: CardDefinition): List<CardScript> = listOf(card.script) + card.cardFaces.map { it.script }

    /** The filters a trigger watches, each with whether it filters spells (true) or permanents. */
    private fun triggerFilters(pattern: EventPattern): List<Pair<GameObjectFilter?, Boolean>> = when (pattern) {
        // An explicit "this or another ..." self arm needs no other card from the deck.
        is EventPattern.AnyOf -> pattern.events.flatMapIndexed { i, event ->
            if (pattern.bindings.getOrNull(i) == TriggerBinding.SELF) emptyList() else triggerFilters(event)
        }
        is EventPattern.SpellCastEvent -> listOf(pattern.spellFilter.takeIf { pattern.player == Player.You } to true)
        is EventPattern.NthSpellCastEvent -> listOf(pattern.spellFilter.takeIf { pattern.player == Player.You } to true)
        is EventPattern.ZoneChangeEvent -> listOf(
            pattern.filter.takeIf {
                pattern.to == Zone.BATTLEFIELD || (pattern.from == Zone.BATTLEFIELD &&
                    (pattern.to == Zone.GRAVEYARD || pattern.sacrificedOrDestroyed))
            } to false,
        )
        is EventPattern.PermanentsEnteredEvent -> listOf(pattern.filter to false)
        is EventPattern.CreaturesYouControlDiedEvent -> listOf(pattern.filter to false)
        is EventPattern.AttackEvent -> listOf(pattern.filter to false)
        // "Whenever you activate an ability of an artifact" (Kurkesh, Onakke Ancient): fired only by
        // the deck's own permanents of that kind.
        is EventPattern.AbilityActivatedEvent -> listOf(pattern.sourceFilter.takeIf { pattern.player == Player.You } to false)
        // "Whenever an Aura becomes attached to this creature" (Brood Keeper, Bramble Elemental):
        // fed by the deck's own Auras. One that only an opponent's attachment fires isn't an ask.
        is EventPattern.BecomesAttachedEvent -> listOf(
            pattern.attachmentFilter.takeIf { pattern.attachmentController == Player.You || pattern.attachmentController == Player.Any } to false,
        )
        else -> emptyList()
    }

    /** The requirement a slot reference ([EffectTarget.ContextTarget] or the DSL's bound target) names. */
    private fun targetRequirement(target: EffectTarget, requirements: List<TargetRequirement>): TargetRequirement? =
        when (target) {
            is EffectTarget.ContextTarget -> requirements.getOrNull(target.index)
            is EffectTarget.BoundVariable -> requirements.firstOrNull { it.id == target.name.substringBefore('[') }
            else -> null
        }

    /** Whether [effect] attaches Equipment to a creature without first taking control of it. */
    private fun relocatesOwnEquipment(effect: Effect): Boolean {
        val leaves = deepLeaves(effect)
        return leaves.any { it is AttachTargetEquipmentToCreatureEffect && it.equipmentTarget != EffectTarget.Self } &&
            leaves.none { it is GainControlEffect }
    }

    private fun deepLeaves(effect: Effect): List<Effect> =
        EffectWalker.payoffLeaves(effect).flatMap {
            when (it) {
                is ForEachEffect -> deepLeaves(it.body)
                // "You may pay {1}. When you do, attach target Equipment …" (Weapons Vendor).
                is ReflexiveTriggerEffect -> deepLeaves(it.reflexiveEffect)
                else -> listOf(it)
            }
        }

    /** The permanents an activation cost sacrifices (other than the source itself). */
    private fun sacrificeFilters(cost: AbilityCost): List<GameObjectFilter> = when (cost) {
        is AbilityCost.Atom -> listOfNotNull((cost.atom as? CostAtom.Sacrifice)?.filter)
        is AbilityCost.Composite -> cost.costs.flatMap(::sacrificeFilters)
        else -> emptyList()
    }

    /** The permanents an activation cost taps (Clock of Omens' "tap two untapped artifacts you control"). */
    private fun tapFilters(cost: AbilityCost): List<GameObjectFilter> = when (cost) {
        is AbilityCost.Atom -> listOfNotNull(
            (cost.atom as? CostAtom.TapPermanents)?.takeIf { it.direction == TapCostDirection.TAP }?.filter,
        )
        is AbilityCost.Composite -> cost.costs.flatMap(::tapFilters)
        else -> emptyList()
    }

    private fun unwrap(ability: StaticAbility): List<StaticAbility> = when (ability) {
        is ConditionalStaticAbility -> unwrap(ability.ability)
        is CompositeStaticAbility -> ability.abilities.flatMap(::unwrap)
        else -> listOf(ability)
    }

    /** The conditions gating [ability], outermost first, through nested and composite statics. */
    private fun conditionsOf(ability: StaticAbility): List<Condition> = when (ability) {
        is ConditionalStaticAbility -> listOf(ability.condition) + conditionsOf(ability.ability)
        is CompositeStaticAbility -> ability.abilities.flatMap(::conditionsOf)
        else -> emptyList()
    }

    /** The group a static helps, when it helps a group on the battlefield rather than one creature. */
    private fun groupFilter(ability: StaticAbility): GameObjectFilter? {
        val group: GroupFilter = when (ability) {
            is ModifyStats -> ability.filter.takeIf { ability.powerBonus + ability.toughnessBonus > 0 }
            is GrantDynamicStats -> ability.filter
            is GrantKeyword -> ability.filter
            is GrantTriggeredAbility -> ability.filter
            is GrantActivatedAbility -> ability.filter
            is GrantWard -> ability.filter
            is GrantProtection -> ability.filter
            is GrantProtectionFromToGroup -> ability.filter
            is CantBeBlocked -> ability.filter
            // "Creatures with defender you control can attack as though they didn't have defender",
            // "as long as equipped creature has defender, it can attack …" (Warmonger's Chariot):
            // turned on only by the deck's own defenders.
            is CanAttackDespiteDefender -> ability.filter
            else -> null
        } ?: return null
        return group.baseFilter.takeIf { group.scope is Scope.Battlefield && group.chosenSubtypeKey == null }
    }

    /** The spells a static makes cheaper or faster for you. */
    private fun spellFilter(ability: StaticAbility): GameObjectFilter? = when (ability) {
        // A discount scoped to one alternative cost ("dash costs you pay cost {2} less",
        // Warbringer) cheapens only the spells that have that cost, so it asks for those.
        is ModifySpellCost -> (ability.target as? SpellCostTarget.YouCast)?.filter
            ?.takeIf { reduces(ability.modification) }
            ?.let { filter -> ability.castUsing?.let(filter::withKeyword) ?: filter }
        is GrantFlashToSpellType -> ability.filter
        // Improvise granted asks for the artifacts that pay ([payersOf]), not for the spells.
        is GrantKeywordToOwnSpells -> ability.spellFilter.takeIf { ability.paidWithManaFrom == null && payersOf(ability.keyword) == null }
        else -> null
    }

    private fun reduces(modification: CostModification): Boolean = when (modification) {
        is CostModification.ReduceGeneric, is CostModification.ReduceGenericBy, is CostModification.ReduceColored,
        is CostModification.ReduceColoredPerUnit, is CostModification.ReduceColoredIfAnyTargetMatches -> true
        else -> false
    }

    private fun opponents(filter: GameObjectFilter): Boolean =
        filter.controllerPredicate in OPPONENT_SCOPES || CardIntentAnalyzer.someoneElsesOrOwned(filter.controllerPredicate) || filter.anyOf.any(::opponents)

    private fun namesCreatureType(filter: GameObjectFilter): Boolean = namesSubtypeIn(filter, CREATURE_TYPES)

    /** Treasure, Clue, Food…: what token makers make, not what a deck's printed cards are. */
    private fun namesTokenType(filter: GameObjectFilter): Boolean = namesSubtypeIn(filter, TOKEN_ARTIFACT_TYPES)

    private fun namesSubtypeIn(filter: GameObjectFilter, types: Set<String>): Boolean =
        (filter.cardPredicates + filter.anyOf.flatMap { it.cardPredicates }).any { namesSubtypeIn(it, types) }

    private fun namesSubtypeIn(predicate: CardPredicate, types: Set<String>): Boolean = when (predicate) {
        is CardPredicate.And -> predicate.predicates.any { namesSubtypeIn(it, types) }
        is CardPredicate.Or -> predicate.predicates.any { namesSubtypeIn(it, types) }
        is CardPredicate.Not -> namesSubtypeIn(predicate.predicate, types)
        is CardPredicate.HasSubtype -> predicate.subtype.value in types
        is CardPredicate.HasAnyOfSubtypes -> predicate.subtypes.any { it.value in types }
        else -> false
    }

    private val CREATURE_TYPES: Set<String> = Subtype.ALL_CREATURE_TYPES.toSet()

    private val TOKEN_ARTIFACT_TYPES: Set<String> = setOf(
        "Blood", "Clue", "Food", "Gold", "Incubator", "Junk", "Map", "Mutagen", "Powerstone", "Treasure",
    )

    private val OPPONENT_SCOPES: Set<ControllerPredicate> = setOf(
        ControllerPredicate.ControlledByDefendingPlayer,
        ControllerPredicate.ControlledByTargetOpponent,
    )
}
