package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GarlandRoyalKidnapperScenarioTest : ScenarioTestBase() {
    init {
        test("Control and the stolen-creature bonus end together upon succession") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Garland, Royal Kidnapper")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Garland, Royal Kidnapper").error shouldBe null
            game.resolveStack()
            // The only eligible opponent can be chosen automatically before the theft trigger.
            val decision = game.getPendingDecision() as? ChooseTargetsDecision
            if (decision != null && game.player2Id in decision.legalTargets[0].orEmpty()) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }
            if (game.hasPendingDecision()) game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player2Id
            game.state.projectedState.getController(bear) shouldBe game.player1Id
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state = com.wingedsheep.engine.mechanics.monarch.MonarchService
                .become(game.state, game.player1Id, "Succession").first
            game.state.projectedState.getController(bear) shouldBe game.player2Id
            game.state.projectedState.getPower(bear) shouldBe 2
        }
    }
}
