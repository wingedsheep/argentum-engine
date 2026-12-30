package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.KeywordAbility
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
     * [spellId] is the card being cast (or the spell on the stack): what a grant's filter and zone are
     * judged against. Without it only a grant for every spell, from any zone, applies.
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
        forEachGrant(state, playerId, cardDef, Keyword.CASUALTY, spellId) { _, grant, _, _ ->
            grant?.keywordParameter?.let { return KeywordAbility.Casualty(it) }
        }
        return null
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
        val spell = ProposedSpell(state, playerId, cardDef, spellId)
        if (includePending) for (rider in state.pendingNextSpellKeywords) {
            if (rider.controllerId == playerId && (keyword == null || rider.keyword == keyword) &&
                spell.matches(rider.spellFilter, rider.sourceId, playerId)
            ) accept(rider.sourceId, null, 0, null)
        }
        for (grant in state.projectedState.liveStaticGrants) {
            val ability = grant.ability as? GrantKeywordToOwnSpells ?: continue
            if (keyword != null && ability.keyword != keyword) continue
            if (applies(ability, grant.entityId, grant.entityId, spell)) accept(grant.entityId, ability, 0, grant)
        }
        for (permanentId in state.abilitySources()) {
            val controllerId = state.projectedState.getController(permanentId)
                ?: state.getEntity(permanentId)?.get<ControllerComponent>()?.playerId ?: continue
            for ((index, static) in state.functioningPrintedStatics(permanentId, cardRegistry).withIndex()) {
                val gate = static as? ConditionalStaticAbility
                val ability = (gate?.ability ?: static) as? GrantKeywordToOwnSpells ?: continue
                if (keyword != null && ability.keyword != keyword) continue
                if (gate != null && !predicateEvaluator.conditions.evaluate(
                        state, gate.condition, EffectContext(sourceId = permanentId, controllerId = controllerId))) continue
                if (applies(ability, permanentId, controllerId, spell)) accept(permanentId, ability, index, null)
            }
        }
    }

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

    /** Whether [grant], held by [sourceId] for [controllerId], gives its keyword to [spell]. */
    private fun applies(
        grant: GrantKeywordToOwnSpells, sourceId: EntityId, controllerId: EntityId, spell: ProposedSpell,
    ): Boolean {
        val state = spell.state
        if (!affectsCaster(grant, state, controllerId, spell.casterId)) return false
        if ((grant.fromZone != null || grant.fromZoneOtherThan != null) && !coversZone(grant, spell.zone)) return false
        grant.paidWithManaFrom?.let { type ->
            val paid = spell.id?.let { state.getEntity(it)?.get<SpellOnStackComponent>() }
            if ((paid?.manaSpentByCardType?.get(type) ?: 0) == 0) return false
        }
        if (!grant.firstEachTurn) return spell.matches(grant.spellFilter, sourceId, controllerId)

        // Cast-trigger detection runs after the new record is appended. Judge the current
        // and prior spells alike, including the value of X chosen for this cast (CR 202.3e).
        // At proposal time every record is prior, even earlier casts of this same card.
        val casts = state.spellsCastThisTurnByPlayer[spell.casterId].orEmpty()
        val current = casts.lastOrNull()?.takeIf { spell.id != null && it.sourceEntityId == spell.id && spell.isOnStack }
        if (current != null) {
            if (!predicateEvaluator.matchesFilter(current, grant.spellFilter, state = state)) return false
        } else if (!spell.matches(grant.spellFilter, sourceId, controllerId)) return false
        return casts.none { cast ->
            cast !== current && coversZone(grant, cast.castFromZone) &&
                predicateEvaluator.matchesFilter(cast, grant.spellFilter, state = state)
        }
    }

    /** The card [id] as [casterId] casts it with the characteristics of [definition], the face being cast. */
    private inner class ProposedSpell(
        val state: GameState, val casterId: EntityId, private val definition: CardDefinition, val id: EntityId?,
    ) {
        val isOnStack get() = id != null && state.getEntity(id)?.has<SpellOnStackComponent>() == true
        val zone by lazy(LazyThreadSafetyMode.NONE) { castZone(state, id) }

        /** A spell on the stack already is the face it was cast as, with its X; a card still elsewhere is judged as that face. */
        private val judged by lazy(LazyThreadSafetyMode.NONE) {
            val card = id?.let { state.getEntity(it)?.get<CardComponent>() }
            if (card == null || isOnStack) state
            else FlashTypeGrants.proposedFace(state, id, cardRegistry.getCard(card.cardDefinitionId), definition)
        }

        /** Whether [filter], read by [sourceId] for [controllerId], covers this spell. Without a card only an open filter does. */
        fun matches(filter: GameObjectFilter, sourceId: EntityId?, controllerId: EntityId): Boolean =
            if (id == null) filter == GameObjectFilter.Any
            else predicateEvaluator.matches(
                judged, state.projectedState, id, filter, PredicateContext(controllerId = controllerId, sourceId = sourceId),
            )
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
