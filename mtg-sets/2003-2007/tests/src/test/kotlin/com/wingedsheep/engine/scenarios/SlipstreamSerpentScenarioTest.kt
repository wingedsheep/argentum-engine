package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Slipstream Serpent — can't attack unless defending player controls an Island; when you control no
 * Islands, sacrifice it.
 */
class SlipstreamSerpentScenarioTest : ScenarioTestBase() {
    init {
        fun board(opponentIsland: Boolean) = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withCardOnBattlefield(1, "Slipstream Serpent")
            .withCardOnBattlefield(1, "Island")
            .withCardOnBattlefield(2, if (opponentIsland) "Island" else "Plains")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")

        test("can't attack a player without an Island") {
            val game = board(opponentIsland = false).build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Slipstream Serpent" to 2)).error.shouldNotBeNull()
        }

        test("can attack a player who controls an Island") {
            val game = board(opponentIsland = true).build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Slipstream Serpent" to 2)).error shouldBe null
        }

        test("is sacrificed once its controller controls no Islands") {
            val game = board(opponentIsland = true)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Stone Rain")
                .build()
            val myIsland = game.findPermanents("Island").single { game.state.projectedState.getController(it) == game.player1Id }
            game.castSpell(1, "Stone Rain", myIsland).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Slipstream Serpent") shouldBe true
        }
    }
}
