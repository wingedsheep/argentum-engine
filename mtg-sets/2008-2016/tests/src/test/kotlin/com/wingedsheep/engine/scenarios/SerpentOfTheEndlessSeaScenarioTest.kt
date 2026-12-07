package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Serpent of the Endless Sea (M10) — P/T each equal to the number of Islands you control; can't
 * attack unless defending player controls an Island.
 */
class SerpentOfTheEndlessSeaScenarioTest : ScenarioTestBase() {
    private fun board(opponentLand: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Serpent of the Endless Sea")
        .withLandsOnBattlefield(1, "Island", 3)
        .withLandsOnBattlefield(2, opponentLand, 2)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()

    init {
        test("P/T count only your Islands; can't attack a player with no Island") {
            val game = board(opponentLand = "Forest")
            val serpent = game.findPermanent("Serpent of the Endless Sea")!!
            game.state.projectedState.getPower(serpent) shouldBe 3
            game.state.projectedState.getToughness(serpent) shouldBe 3

            withClue("the defending player controls no Island") {
                game.declareAttackers(mapOf("Serpent of the Endless Sea" to 2)).error shouldNotBe null
            }
        }

        test("can attack when the defending player controls an Island") {
            val game = board(opponentLand = "Island")
            val serpent = game.findPermanent("Serpent of the Endless Sea")!!
            withClue("the opponent's Islands don't count") {
                game.state.projectedState.getPower(serpent) shouldBe 3
            }
            game.declareAttackers(mapOf("Serpent of the Endless Sea" to 2)).error shouldBe null
        }
    }
}
