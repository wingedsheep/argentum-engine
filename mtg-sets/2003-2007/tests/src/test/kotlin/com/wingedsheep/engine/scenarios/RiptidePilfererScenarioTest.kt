package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Riptide Pilferer (PLC #60): combat damage to a player makes that player discard a card; morph {U}.
 */
class RiptidePilfererScenarioTest : ScenarioTestBase() {

    init {
        test("the damaged player chooses and discards a card") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Riptide Pilferer")
                .withCardInHand(1, "Island")
                .withCardInHand(2, "Hill Giant")
                .withCardInHand(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Riptide Pilferer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInHand(2, "Hill Giant")).error shouldBe null

            game.getLifeTotal(2) shouldBe 19
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 1
        }

        test("cast face down for {3}, it turns face up for {U}") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Riptide Pilferer")
                .withLandsOnBattlefield(1, "Island", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Riptide Pilferer").single()

            game.execute(CastSpell(game.player1Id, card, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            val creature = game.state.getBattlefield().single { game.state.getEntity(it)!!.has<FaceDownComponent>() }
            game.state.projectedState.getPower(creature) shouldBe 2

            game.execute(TurnFaceUp(playerId = game.player1Id, sourceId = creature)).error shouldBe null
            game.state.getEntity(creature)!!.has<FaceDownComponent>() shouldBe false
            game.state.projectedState.getPower(creature) shouldBe 1
        }
    }
}
