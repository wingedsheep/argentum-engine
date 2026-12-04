package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Knight Exemplar (M11 #20): "First strike. Other Knight creatures you control get +1/+1 and have
 * indestructible." Rulings: a simultaneous destroy takes only the Exemplar (2010-08-15), and a
 * Knight carrying lethal damage dies once the Exemplar leaves (2013-07-01).
 */
class KnightExemplarScenarioTest : ScenarioTestBase() {

    init {
        context("Knight Exemplar") {

            test("other Knights get +1/+1 and indestructible; the Exemplar itself gets neither") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Knight Exemplar")
                    .withCardOnBattlefield(1, "White Knight")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val projected = game.state.projectedState
                val exemplar = game.findPermanent("Knight Exemplar")!!
                val knight = game.findPermanent("White Knight")!!
                val lions = game.findPermanent("Savannah Lions")!!

                projected.getPower(knight) shouldBe 3
                projected.getToughness(knight) shouldBe 3
                projected.hasKeyword(knight, Keyword.INDESTRUCTIBLE) shouldBe true
                projected.getPower(exemplar) shouldBe 2
                projected.hasKeyword(exemplar, Keyword.INDESTRUCTIBLE) shouldBe false
                projected.hasKeyword(exemplar, Keyword.FIRST_STRIKE) shouldBe true
                withClue("a non-Knight is not affected") {
                    projected.getPower(lions) shouldBe 1
                    projected.hasKeyword(lions, Keyword.INDESTRUCTIBLE) shouldBe false
                }
            }

            test("Day of Judgment destroys the Exemplar but spares the other Knight") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Knight Exemplar")
                    .withCardOnBattlefield(1, "White Knight")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withCardInHand(1, "Day of Judgment")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val exemplar = game.findPermanent("Knight Exemplar")!!
                val knight = game.findPermanent("White Knight")!!
                val lions = game.findPermanent("Savannah Lions")!!

                game.castSpell(1, "Day of Judgment").error shouldBe null
                game.resolveStack()

                game.state.getGraveyard(game.player1Id) shouldContain exemplar
                game.state.getGraveyard(game.player2Id) shouldContain lions
                withClue("indestructible is read off the board before the wipe (2010-08-15 ruling)") {
                    game.state.getBattlefield() shouldContain knight
                }
            }

            test("a Knight holding lethal damage dies once the Exemplar leaves") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Knight Exemplar")
                    .withCardOnBattlefield(1, "White Knight")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withCardInHand(1, "Lightning Bolt")
                    .withCardInHand(1, "Shock")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val exemplar = game.findPermanent("Knight Exemplar")!!
                val knight = game.findPermanent("White Knight")!!

                game.castSpell(1, "Lightning Bolt", targetId = knight).error shouldBe null
                game.resolveStack()
                withClue("3 damage is lethal to the 3/3 Knight, but it is indestructible") {
                    game.state.getBattlefield() shouldContain knight
                }

                game.castSpell(1, "Shock", targetId = exemplar).error shouldBe null
                game.resolveStack()

                game.state.getBattlefield() shouldNotContain exemplar
                withClue("back to a 2/2 without indestructible, with 3 damage marked (2013-07-01 ruling)") {
                    game.state.getBattlefield() shouldNotContain knight
                }
            }
        }
    }
}
