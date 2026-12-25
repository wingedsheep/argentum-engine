package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.controlledLiveStaticAbilities
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.ForetoldComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.addMayPlayPermission
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.conditions.SourceForetoldOnPriorTurn
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantForetellToCardsInHand
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayForetellOnAnyTurn

/**
 * Single source of truth for "can this card in hand be foretold, for what later cost, and when?" —
 * read by both [com.wingedsheep.engine.legalactions.enumerators.ForetellEnumerator] and
 * [com.wingedsheep.engine.handlers.actions.ability.ForetellCardHandler] so what is offered is what is
 * accepted.
 *
 * Foretell (CR 702.143) is printed on the card ([KeywordAbility.Foretell]) or granted to cards in
 * hand by a battlefield [GrantForetellToCardsInHand] (Dream Devourer). A printed foretell wins — the grant
 * is to cards "without foretell". The timing is "any time you have priority during your turn"
 * (CR 116.2h) unless the player controls a [MayForetellOnAnyTurn] (Cosmos Charger).
 */
object ForetellGrants {

    /**
     * The foretell cost [cardId] would be cast for later if [playerId] foretold it now, or null if it
     * can't be foretold. A grant's cost is the card's mana cost with the grant's reduction taken off
     * its generic part (CR 118.7 — a reduction never removes coloured pips).
     */
    fun effectiveForetellCost(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): ManaCost? {
        cardDef.keywordAbilities.firstOrNull { it is KeywordAbility.Foretell }
            ?.let { return (it as KeywordAbility.Foretell).cost }

        // "Equal to its mana cost" — a card with no mana cost has an unpayable foretell cost
        // (CR 118.6), so it gains nothing it could cast. A split card is cast from exile by half,
        // each at its own price ([grantedFaceForetellCosts]).
        if (cardDef.hasNoManaCost) return null
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return null
        val grant = applicableGrant(state, cardId, playerId, cardRegistry, predicateEvaluator) ?: return null
        return cardComponent.manaCost.reduceGeneric(grant.costReduction)
    }

    /**
     * The foretell cost of each of [cardDef]'s **alternative** faces — keyed by face name — when a
     * [GrantForetellToCardsInHand] gives it foretell: "equal to its mana cost reduced by {2}" reads
     * the face actually cast from exile (Dream Devourer ruling: a foretold Kolvori, God of Kinship
     * is cast as Kolvori for {G}{G} or as The Ringhart Crest for {G}). Empty for printed foretell —
     * one cost for the card — and for a card with no alternative face. Land faces are left out: a
     * foretold card is cast, never played as a land.
     */
    fun grantedFaceForetellCosts(
        state: GameState,
        cardId: EntityId,
        cardDef: CardDefinition,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Map<String, ManaCost> {
        if (cardDef.keywordAbilities.any { it is KeywordAbility.Foretell }) return emptyMap()
        val grant = applicableGrant(state, cardId, playerId, cardRegistry, predicateEvaluator) ?: return emptyMap()
        return reducedFaceCosts(cardDef, grant.costReduction)
    }

    fun reducedFaceCosts(cardDef: CardDefinition, reduction: Int): Map<String, ManaCost> = buildMap {
        AlternativeFaceCasts.spellFaceIndices(cardDef).map { cardDef.cardFaces[it] }.forEach {
            put(it.name, it.manaCost.reduceGeneric(reduction))
        }
        ModalDfcCasts.castFace(cardDef)?.let { put(it.name, it.manaCost.reduceGeneric(reduction)) }
    }

    /** Being foretold and performing the special action are separate. Only the action emits ForetoldEvent. */
    fun markForetold(
        state: GameState,
        cardId: EntityId,
        playerId: EntityId,
        cost: ManaCost?,
        faceCosts: Map<String, ManaCost>,
        otherCost: ManaCost? = null,
    ): GameState {
        val marked = state.updateEntity(cardId) { c ->
            c.with(ForetoldComponent(controllerId = playerId, turnForetold = state.turnNumber))
                .with(FaceDownComponent)
        }
        // A land or a card without a mana cost can become foretold but cannot be played this way.
        if (cost == null) return marked
        val priced = marked.updateEntity(cardId) { c ->
            c.with(PlayWithFixedAlternativeManaCostComponent(
                controllerId = playerId,
                fixedCost = cost,
                faceCosts = faceCosts,
                otherFixedCost = otherCost?.takeUnless { it == cost },
            ))
        }
        val (permissionId, next) = priced.newEntity()
        return next.addMayPlayPermission(MayPlayPermission(
            id = permissionId,
            cardIds = setOf(cardId),
            controllerId = playerId,
            sourceId = cardId,
            condition = SourceForetoldOnPriorTurn,
            permanent = true,
            nonLandOnly = true,
            timestamp = state.timestamp,
        ))
    }

    private fun applicableGrant(
        state: GameState,
        cardId: EntityId,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): GrantForetellToCardsInHand? {
        val context = PredicateContext(controllerId = playerId)
        return state.controlledLiveStaticAbilities(playerId, cardRegistry).map { it.second }
            .filterIsInstance<GrantForetellToCardsInHand>()
            .firstOrNull { predicateEvaluator.matches(state, state.projectedState, cardId, it.filter, context) }
    }

    /** Whether [playerId] may take the foretell special action right now (CR 116.2h). */
    fun mayForetellNow(state: GameState, playerId: EntityId, cardRegistry: CardRegistry): Boolean =
        state.hasPriority(playerId) &&
            (state.isActiveTurnFor(playerId) ||
                state.controlledLiveStaticAbilities(playerId, cardRegistry).any { it.second is MayForetellOnAnyTurn })
}
