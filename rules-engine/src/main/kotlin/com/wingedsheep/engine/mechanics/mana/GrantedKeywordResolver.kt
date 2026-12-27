package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import kotlinx.serialization.Serializable

/** A static replicate grant belongs to one battlefield visit and ability, or to a player's ongoing effect. */
@Serializable
data class ReplicateSource(
    val visit: ObjectRef?,
    val abilityIndex: Int,
    val ability: GrantKeywordToOwnSpells,
    val playerGrant: GrantedStaticAbility? = null,
)

/**
 * Resolves whether a spell being cast effectively has a given keyword, either because it is
 * printed on the card or because a permanent the caster controls grants it via
 * [GrantKeywordToOwnSpells] (e.g., Eirdu: "Creature spells you cast have convoke.").
 *
 * Kept as a small utility separate from [AlternativePaymentHandler] so the lookup can be shared
 * across the enumerator, the cost utils, and the payment handler without cycles.
 */
class GrantedKeywordResolver(
    private val cardRegistry: CardRegistry
) {
    private val predicateEvaluator by lazy { com.wingedsheep.engine.handlers.PredicateEvaluator(cardRegistry) }

    /**
     * Does [cardDef], if cast by [playerId] in [state], effectively have [keyword]?
     *
     * Returns true if either the card prints the keyword or at least one battlefield permanent
     * controlled by [playerId] has a [GrantKeywordToOwnSpells] static ability whose
     * `spellFilter` matches [cardDef].
     *
     * [spellId] is the card being cast (or the spell on the stack). It is only needed to honour a
     * zone-scoped grant ([GrantKeywordToOwnSpells.fromZone] — "spells you cast from exile have
     * convoke"); without it such a grant fails closed.
     */
    fun hasKeyword(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword,
        spellId: EntityId? = null
    ): Boolean {
        if (cardDef.keywords.contains(keyword)) return true
        return findGrant(state, playerId, cardDef, keyword, spellId) != null
    }

    /** One instance of blitz a spell has: printed when [source] is null, else granted by [source]. */
    class BlitzInstance(val source: EntityId?, val ability: KeywordAbility.Blitz)

    /**
     * Every instance of blitz [cardDef] has, one for each cost. Its controller may use any one of them
     * (CR 702.152b). A grant can supply its own cost; otherwise it is the spell's mana cost.
     */
    fun blitzInstances(
        state: GameState, playerId: EntityId, cardDef: CardDefinition, spellId: EntityId
    ): List<BlitzInstance> {
        val printed = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Blitz>().map { BlitzInstance(null, it) }
        val granted = buildList {
            if (cardDef.typeLine.isCreature) forEachGrant(state, playerId, cardDef, Keyword.BLITZ, spellId) { source, grant, _, _ ->
                add(BlitzInstance(source, KeywordAbility.Blitz(grant?.keywordCost ?: cardDef.manaCost)))
            }
        }
        return (printed + granted).distinctBy { it.ability.cost to it.ability.additionalCost }
    }

    /** The instance [source] names, or the first when the action leaves it open. */
    fun blitz(
        state: GameState, playerId: EntityId, cardDef: CardDefinition, spellId: EntityId, source: EntityId? = null
    ): KeywordAbility.Blitz? =
        blitzInstances(state, playerId, cardDef, spellId).firstOrNull { source == null || it.source == source }?.ability

    /** Distinct replicate abilities are paid and trigger independently, even at the same price. */
    fun replicateCosts(
        state: GameState, playerId: EntityId, cardDef: CardDefinition, spellId: EntityId
    ): List<KeywordAbility.OptionalAdditionalCost> = buildList {
        forEachReplicateGrant(state, playerId, cardDef, spellId) { _, grant, _, _ ->
            val cost = grant?.keywordCost?.toString() ?: grant?.keywordParameter?.let { "{$it}" }
                ?: cardDef.manaCost.toString()
            add(KeywordAbility.replicate(cost) as KeywordAbility.OptionalAdditionalCost)
        }
    }

    /** In payment order. Printed and next-spell instances need no continuing source. */
    internal fun replicateSources(
        state: GameState, playerId: EntityId, cardDef: CardDefinition, spellId: EntityId
    ): List<ReplicateSource?> = buildList {
        for (ability in cardDef.keywordAbilities) {
            if (ability is KeywordAbility.OptionalAdditionalCost && ability.declaredSlot == ChoiceSlot.REPLICATED) add(null)
        }
        forEachReplicateGrant(state, playerId, cardDef, spellId) { source, grant, index, playerGrant ->
            add(grant?.let { ReplicateSource(state.objectRef(source), index, it, playerGrant) })
        }
    }

    private inline fun forEachReplicateGrant(
        state: GameState, playerId: EntityId, cardDef: CardDefinition, spellId: EntityId,
        accept: (EntityId, GrantKeywordToOwnSpells?, Int, GrantedStaticAbility?) -> Unit,
    ) {
        forEachGrant(state, playerId, cardDef, Keyword.REPLICATE, spellId) { source, grant, index, playerGrant ->
            // No mana cost is unpayable. A printed {0} is payable.
            if (grant?.keywordCost != null || grant?.keywordParameter != null || !cardDef.manaCost.isEmpty()) {
                accept(source, grant, index, playerGrant)
            }
        }
    }

    /**
     * The casualty [cardDef] has when cast by [playerId] (CR 702.153): the printed
     * [KeywordAbility.Casualty] first — which may be casualty X and carry copy riders — then a
     * granting source's [GrantKeywordToOwnSpells.keywordParameter] as a plain casualty N.
     * Returns null when the spell does not have casualty.
     */
    fun casualty(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        spellId: EntityId? = null
    ): KeywordAbility.Casualty? {
        val printed = cardDef.keywordAbilities
            .filterIsInstance<KeywordAbility.Casualty>()
            .firstOrNull()
        if (printed != null) return printed
        val grantSource = findGrant(state, playerId, cardDef, Keyword.CASUALTY, spellId) ?: return null
        val spellZone by lazy(LazyThreadSafetyMode.NONE) { castZone(state, spellId) }
        val sourceDef = state.getEntity(grantSource)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return null
        return sourceDef.script.staticAbilities.withTextChangesOf(state, grantSource)
            .filterIsInstance<GrantKeywordToOwnSpells>()
            .firstOrNull { it.keyword == Keyword.CASUALTY && grantApplies(it, state, playerId, spellId, cardDef, state.projectedState.spellColors(playerId, cardDef.colors, spellId)) { spellZone } }
            ?.keywordParameter
            ?.let { KeywordAbility.Casualty(it) }
    }

    /**
     * Find the first source granting [keyword] to [cardDef] when cast by [playerId]. Null accepts any keyword.
     * Returns null if no grant applies (or none exists).
     */
    fun findGrant(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword?,
        spellId: EntityId? = null,
        includePending: Boolean = true,
    ): EntityId? {
        forEachGrant(state, playerId, cardDef, keyword, spellId, includePending) { source, _, _, _ -> return source }
        return null
    }

    /**
     * Count how many battlefield permanents controlled by [playerId] grant [keyword] to [cardDef]
     * via [GrantKeywordToOwnSpells]. Unlike [findGrant], this does not short-circuit — each grant
     * counts as a separate instance, which matters for "each instance triggers separately"
     * keywords like STORM (CR 702.40b: e.g. two Prismaris grant two storm triggers).
     */
    fun countGrants(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword,
        spellId: EntityId? = null
    ): Int {
        var count = 0
        forEachGrant(state, playerId, cardDef, keyword, spellId) { _, _, _, _ -> count++ }
        return count
    }

    /**
     * One entry for each grant [countGrants] counts: its [GrantKeywordToOwnSpells.keywordParameter],
     * null when the grant has none. Two Thrumming Stones give a spell ripple 4 twice: `[4, 4]`.
     */
    fun grantParameters(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword,
        spellId: EntityId? = null
    ): List<Int?> = buildList {
        forEachGrant(state, playerId, cardDef, keyword, spellId) { _, grant, _, _ -> add(grant?.keywordParameter) }
    }

    /** A next-spell grant is independent of its former permanent and has no static ability. */
    private inline fun forEachGrant(
        state: GameState,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword?,
        spellId: EntityId?,
        includePending: Boolean = true,
        accept: (EntityId, GrantKeywordToOwnSpells?, Int, GrantedStaticAbility?) -> Unit,
    ) {
        val colors = state.projectedState.spellColors(playerId, cardDef.colors, spellId)
        if (includePending) for (rider in state.pendingNextSpellKeywords) {
            if (riderApplies(rider, playerId, cardDef, keyword, colors)) accept(rider.sourceId, null, 0, null)
        }
        val spellZone by lazy(LazyThreadSafetyMode.NONE) { castZone(state, spellId) }
        for (grant in state.projectedState.liveStaticGrants) {
            val ability = grant.ability as? GrantKeywordToOwnSpells ?: continue
            if (affectsCaster(ability, state, grant.entityId, playerId) && (keyword == null || ability.keyword == keyword) &&
                grantApplies(ability, state, playerId, spellId, cardDef, colors) { spellZone }
            ) {
                accept(grant.entityId, ability, 0, grant)
            }
        }
        for (permanentId in state.abilitySources()) {
            val controllerId = state.projectedState.getController(permanentId)
                ?: state.getEntity(permanentId)?.get<ControllerComponent>()?.playerId ?: continue
            val sourceDef = state.functioningCardDefinition(permanentId, cardRegistry) ?: continue
            for ((index, ability) in sourceDef.script.staticAbilities.withTextChangesOf(state, permanentId).withIndex()) {
                if (ability is GrantKeywordToOwnSpells &&
                    affectsCaster(ability, state, controllerId, playerId) &&
                    (keyword == null || ability.keyword == keyword) &&
                    grantApplies(ability, state, playerId, spellId, cardDef, colors) { spellZone }
                ) {
                    accept(permanentId, ability, index, null)
                }
            }
        }
    }

    private fun riderApplies(
        rider: com.wingedsheep.engine.state.PendingNextSpellKeyword,
        playerId: EntityId,
        cardDef: CardDefinition,
        keyword: Keyword?,
        colors: Set<Color>
    ): Boolean = rider.controllerId == playerId && (keyword == null || rider.keyword == keyword) &&
        matchesSpellFilter(rider.spellFilter, cardDef, colors)

    private fun affectsCaster(
        grant: GrantKeywordToOwnSpells, state: GameState, controllerId: EntityId, casterId: EntityId,
    ): Boolean = when (grant.player) {
        Player.Each -> true
        Player.EachOpponent -> state.areOpponents(casterId, controllerId)
        else -> casterId == controllerId
    }

    /** Whether [grant] covers a spell cast from [zone]. A grant that names a zone doesn't cover an unknown one. */
    private fun coversZone(grant: GrantKeywordToOwnSpells, zone: Zone?): Boolean =
        (grant.fromZone == null || zone == grant.fromZone) &&
            (grant.fromZoneOtherThan == null || (zone != null && zone != grant.fromZoneOtherThan))

    private inline fun grantApplies(
        grant: GrantKeywordToOwnSpells,
        state: GameState,
        playerId: EntityId,
        spellId: EntityId?,
        cardDef: CardDefinition,
        colors: Set<Color>,
        castZone: () -> Zone?,
    ): Boolean {
        if ((grant.fromZone != null || grant.fromZoneOtherThan != null) && !coversZone(grant, castZone())) return false
        if (!grant.firstEachTurn) return matchesSpellFilter(grant.spellFilter, cardDef, colors)

        // Cast-trigger detection runs after the new record is appended. Judge the current
        // and prior spells alike, including the value of X chosen for this cast (CR 202.3e).
        // At proposal time every record is prior, even earlier casts of this same card.
        val casts = state.spellsCastThisTurnByPlayer[playerId].orEmpty()
        val current = casts.lastOrNull()?.takeIf {
            spellId != null && it.sourceEntityId == spellId && state.getEntity(spellId)?.has<SpellOnStackComponent>() == true
        }
        if (current != null) {
            if (!predicateEvaluator.matchesFilter(current, grant.spellFilter, state = state)) return false
        } else if (!matchesSpellFilter(grant.spellFilter, cardDef, colors)) return false
        return casts.none { cast ->
            cast !== current && coversZone(grant, cast.castFromZone) &&
                predicateEvaluator.matchesFilter(cast, grant.spellFilter, state = state)
        }
    }

    /**
     * Match a spell's [cardDef] against a [GameObjectFilter] using the card's printed
     * characteristics, except [colors]: the spell's actual ones (Mycosynth Lattice). Only a narrow set of predicates is supported because spells being cast
     * don't yet have battlefield state — the caller knows the card, not an entity.
     */
    private fun matchesSpellFilter(filter: GameObjectFilter, cardDef: CardDefinition, colors: Set<Color>): Boolean {
        // GameObjectFilter.Any / empty predicates match everything.
        if (filter.cardPredicates.isEmpty() && filter.controllerPredicate == null) return true
        return filter.cardPredicates.all { matchesPredicate(it, cardDef, colors) }
    }

    /**
     * Evaluate a single [CardPredicate] against a [CardDefinition]. Recurses through the
     * boolean combinators ([CardPredicate.And]/[Or]/[Not]) so combined-type filters such as
     * [GameObjectFilter.InstantOrSorcery] (an `Or` of `IsInstant`/`IsSorcery`) resolve, which
     * is what "instant and sorcery spells you cast have storm" needs.
     */
    private fun matchesPredicate(predicate: CardPredicate, cardDef: CardDefinition, colors: Set<Color>): Boolean =
        when (predicate) {
            is CardPredicate.And -> predicate.predicates.all { matchesPredicate(it, cardDef, colors) }
            is CardPredicate.Or -> predicate.predicates.any { matchesPredicate(it, cardDef, colors) }
            is CardPredicate.Not -> !matchesPredicate(predicate.predicate, cardDef, colors)
            CardPredicate.IsCreature -> cardDef.typeLine.isCreature
            CardPredicate.IsNoncreature -> !cardDef.typeLine.isCreature
            CardPredicate.IsArtifact -> cardDef.typeLine.isArtifact
            CardPredicate.IsEnchantment -> cardDef.typeLine.isEnchantment
            CardPredicate.IsInstant -> cardDef.typeLine.isInstant
            CardPredicate.IsSorcery -> cardDef.typeLine.isSorcery
            CardPredicate.IsKindred -> cardDef.typeLine.isKindred
            CardPredicate.IsLand -> cardDef.typeLine.isLand
            CardPredicate.IsNonland -> !cardDef.typeLine.isLand
            CardPredicate.IsLegendary -> cardDef.typeLine.isLegendary
            CardPredicate.IsSnow -> cardDef.typeLine.isSnow
            CardPredicate.IsNonlegendary -> !cardDef.typeLine.isLegendary
            CardPredicate.IsPermanent -> cardDef.typeLine.isPermanent
            CardPredicate.IsNonenchantment -> !cardDef.typeLine.isEnchantment
            CardPredicate.IsNonartifact -> !cardDef.typeLine.isArtifact
            CardPredicate.IsToken, CardPredicate.IsNontoken -> true
            is CardPredicate.HasSubtype -> cardDef.characteristicTypeLine.subtypes.any { it == predicate.subtype }
            is CardPredicate.HasAnyOfSubtypes -> cardDef.characteristicTypeLine.subtypes.any { predicate.subtypes.contains(it) }
            is CardPredicate.HasColor -> colors.contains(predicate.color)
            CardPredicate.IsColorless -> colors.isEmpty()
            CardPredicate.IsMulticolored -> colors.size >= 2
            CardPredicate.IsMonocolored -> colors.size == 1
            is CardPredicate.HasExactlyColors -> colors.size == predicate.count
            is CardPredicate.ManaValueAtLeast -> cardDef.cmc >= predicate.min
            CardPredicate.IsDoubleFaced -> cardDef.isDoubleFaced
            // Fail closed: an unhandled predicate cannot be evaluated against a
            // CardDefinition alone, so we conservatively refuse to grant the keyword
            // rather than silently match every spell. Add explicit handling here when
            // a new spell-filter predicate is needed (e.g. ManaValue, NameEquals).
            else -> false
        }

    companion object {
        /**
         * The zone [spellId] is cast from (CR 601.2a): the recorded origin once it is a spell on
         * the stack, else the hand / graveyard / exile / library / command zone it is still sitting in while
         * the cast is proposed and paid for. Null when unknown — a zone-scoped grant then fails closed.
         */
        fun castZone(state: GameState, spellId: EntityId?): Zone? {
            if (spellId == null) return null
            state.getEntity(spellId)?.get<SpellOnStackComponent>()?.let { return it.castFromZone }
            for (ownerId in state.turnOrder) {
                for (zone in CASTABLE_FROM) {
                    if (spellId in state.getZone(ZoneKey(ownerId, zone))) return zone
                }
            }
            return null
        }

        private val CASTABLE_FROM = listOf(Zone.HAND, Zone.GRAVEYARD, Zone.EXILE, Zone.LIBRARY, Zone.COMMAND)
    }
}
