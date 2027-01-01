package com.wingedsheep.engine.core

import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * Resume after a player chooses which cards to use from their opening hand: cards to begin the
 * game with on the battlefield (CR 103.6a) and cards to reveal (CR 103.6b).
 *
 * The opening-hand phase runs after all mulligans and bottoming complete but before the first turn
 * begins. The starting player and then each other player in turn order is asked one question, a
 * selection over their qualifying cards, with or without any: whether, and how often, a player is
 * asked must not depend on a hidden hand. The picks are then carried out in the order they were
 * made ([TakeOpeningHandActionsContinuation]) before the next player is asked.
 *
 * @property playerId Player making this decision
 */
@Serializable
data class OpeningHandDecisionContinuation(
    val playerId: EntityId,
) : AnswerContinuation

/**
 * Carry out the opening-hand actions [playerId] chose, in order, one card per pass.
 *
 * Each action can pause: a card's own "as this enters, choose …" replacement (Leyline of
 * Transformation's creature type), or its "if you do" rider (Gemstone Caverns' "exile a card from
 * your hand"). The cards still to come wait in this frame beneath that pause. One that has left the
 * hand by then (exiled to Gemstone Caverns) is passed over.
 */
@Serializable
data class TakeOpeningHandActionsContinuation(
    val playerId: EntityId,
    val cardIds: List<EntityId>,
) : AutomaticContinuation

/**
 * Resume after a player answers yes or no for one card in their opening hand, the question asked
 * once per card before [OpeningHandDecisionContinuation]. Kept for replays recorded with it, and for
 * a saved game that was waiting on one.
 *
 * @property playerId Player making this decision (the leyline card's owner)
 * @property leylineCardId The leyline card entity in [playerId]'s hand
 * @property cardName Card name for prompt rendering (avoids a registry lookup at resume time)
 */
@Serializable
data class LeylineDecisionContinuation(
    val playerId: EntityId,
    val leylineCardId: EntityId,
    val cardName: String
) : AnswerContinuation

/**
 * The opening-hand phase goes on: ask the next player their opening-hand question, or begin the
 * first turn once everyone has answered.
 *
 * Parked beneath every opening-hand question, it is auto-resumed (see `LeylineContinuationResumer`)
 * once the answer's actions are done. It survives the asked player leaving the game, which drops
 * their question and actions but not everyone else's game.
 */
@Serializable
data object LeylinePhaseContinuation : AutomaticContinuation
