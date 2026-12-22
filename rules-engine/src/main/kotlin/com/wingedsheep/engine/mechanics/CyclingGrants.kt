package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.components.battlefield.controlledActiveStaticAbilities
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Single source of truth for "which cycling abilities does this card in hand have?" — read by the
 * cycling enumerator and by `CycleCardHandler`'s and `TypecycleCardHandler`'s validate and execute.
 *
 * Cycling (CR 702.29) is either printed ([KeywordAbility.Cycling]) or granted to a card in hand by a
 * battlefield static ([GrantCyclingToCardsInHand]: Rhet-Tomb Mystic's "Each creature card in your hand
 * has cycling {1}{U}", Homing Sliver's "Each Sliver card in each player's hand has slivercycling {3}").
 * A card with both has two cycling abilities and its owner may activate either, so this returns every
 * distinct one, printed first. Identical grants are the same choice and collapse into one option.
 */
object CyclingGrants {

    /**
     * One activatable cycling ability. [grantedBy] is null for a printed one, otherwise the permanent
     * whose [GrantCyclingToCardsInHand] grants it — the identity `CycleCard.grantedBy` and
     * `TypecycleCard.grantedBy` name. [variantIndex] tells apart several typecycling abilities from
     * the same origin (`TypecycleCard.variantIndex`). `CycleCard` carries no index, so one
     * permanent can offer a card only one plain cycling ability.
     */
    data class CyclingOption(val ability: KeywordAbility.Cycling, val grantedBy: EntityId?, val variantIndex: Int = 0)

    /** A live [GrantCyclingToCardsInHand] and the permanent it comes from. */
    data class HandGrant(val sourceId: EntityId, val controllerId: EntityId, val grant: GrantCyclingToCardsInHand)

    /**
     * Every grant reaching [playerId]'s hand, whoever controls the granter. Independent of the card, so
     * a caller walking a whole hand reads it once and passes it to the option lookups.
     */
    fun handGrants(
        state: GameState,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        projected: ProjectedState = state.projectedState
    ): List<HandGrant> = state.turnOrder.flatMap { controllerId ->
        // Live statics only: a granter that lost its abilities or is face down grants nothing, a Class
        // level's grant counts once reached, and a `staticAbility { condition = … }` grant only while
        // its condition holds.
        state.controlledActiveStaticAbilities(controllerId, cardRegistry, predicateEvaluator.conditions) { it is GrantCyclingToCardsInHand }
            .mapNotNull { (sourceId, ability) ->
                (ability as? GrantCyclingToCardsInHand)?.let { HandGrant(sourceId, controllerId, it) }
            }
            .filter {
                val context = PredicateContext(controllerId = controllerId, sourceId = it.sourceId)
                predicateEvaluator.matchesPlayer(state, projected, it.grant.players, playerId, context)
            }
            .toList()
    }

    /**
     * Every grant reaching [cardId] in [playerId]'s hand — one cycling ability each, duplicates
     * included (`ActivatedAbilityPresence` counts them; the option lookups collapse identical ones).
     */
    fun grants(
        state: GameState,
        cardId: EntityId,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        projected: ProjectedState = state.projectedState
    ): List<HandGrant> {
        if (cardId !in state.getZone(ZoneKey(playerId, Zone.HAND))) return emptyList()
        return handGrants(state, playerId, cardRegistry, predicateEvaluator, projected)
            .filter { it.reaches(state, projected, cardId, predicateEvaluator) }
    }

    /** The card's plain cycling abilities (discard, then draw). [handGrants] is the hand's grants. */
    fun plainCyclingOptions(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition,
        handGrants: List<HandGrant>,
        predicateEvaluator: PredicateEvaluator
    ): List<CyclingOption> {
        val printed = printed(cardDef).firstOrNull { it.searchFilter == null }
        return withGrants(
            listOfNotNull(printed?.let { CyclingOption(it, grantedBy = null) }),
            handGrants.filter { it.grant.cycling.searchFilter == null },
            state, cardId, predicateEvaluator
        )
    }

    /** The card's typecycling abilities (discard, then search). [handGrants] is the hand's grants. */
    fun typecyclingOptions(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition,
        handGrants: List<HandGrant>,
        predicateEvaluator: PredicateEvaluator
    ): List<CyclingOption> = withGrants(
        printed(cardDef).filter { it.searchFilter != null }
            .mapIndexed { index, ability -> CyclingOption(ability, grantedBy = null, variantIndex = index) },
        handGrants.filter { it.grant.cycling.searchFilter != null },
        state, cardId, predicateEvaluator
    )

    private fun printed(cardDef: CardDefinition): List<KeywordAbility.Cycling> =
        cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Cycling>()

    private fun withGrants(
        printed: List<CyclingOption>,
        grants: List<HandGrant>,
        state: GameState,
        cardId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): List<CyclingOption> {
        if (grants.isEmpty()) return printed
        val options = printed.toMutableList()
        for ((sourceId, fromSource) in grants.groupBy { it.sourceId }) {
            fromSource.forEachIndexed { index, handGrant ->
                val ability = handGrant.grant.cycling
                if (options.none { it.ability == ability } &&
                    handGrant.reaches(state, state.projectedState, cardId, predicateEvaluator)
                ) options += CyclingOption(ability, grantedBy = sourceId, variantIndex = index)
            }
        }
        return options
    }

    private fun HandGrant.reaches(
        state: GameState,
        projected: ProjectedState,
        cardId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = predicateEvaluator.matches(
        state, projected, cardId, grant.filter, PredicateContext(controllerId = controllerId, sourceId = sourceId)
    )
}
