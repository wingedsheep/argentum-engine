package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Flameblast Dragon (ALA #100) — {4}{R}{R} Creature — Dragon 5/5.
 *
 *   Flying
 *   Whenever this creature attacks, you may pay {X}{R}. If you do, it deals X damage to any target.
 */
class FlameblastDragonScenarioTest : ScenarioTestBase() {
    init {
        context("Flameblast Dragon") {
            fun board() = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Flameblast Dragon", summoningSickness = false)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun attackAndTargetOpponent(game: TestGame) {
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Flameblast Dragon" to 2)).error shouldBe null
                val targets = game.getPendingDecision()
                withClue("the attack trigger asks for its target: $targets") {
                    (targets is ChooseTargetsDecision) shouldBe true
                }
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }

            test("paying {3}{R} deals 3 damage to the target") {
                val game = board()
                attackAndTargetOpponent(game)

                (game.getPendingDecision() is YesNoDecision) shouldBe true
                game.answerYesNo(true).error shouldBe null
                val number = game.getPendingDecision()
                withClue("X is chosen up to what the remaining mana affords: $number") {
                    (number is ChooseNumberDecision) shouldBe true
                    (number as ChooseNumberDecision).maxValue shouldBe 3
                }
                game.chooseNumber(3).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }

            test("declining to pay deals no damage") {
                val game = board()
                attackAndTargetOpponent(game)

                (game.getPendingDecision() is YesNoDecision) shouldBe true
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
