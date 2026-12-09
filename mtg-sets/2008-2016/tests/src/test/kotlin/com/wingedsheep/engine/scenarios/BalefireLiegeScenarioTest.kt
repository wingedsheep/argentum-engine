package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Balefire Liege (EVE #132) — {2}{R/W}{R/W}{R/W} Creature — Spirit Horror 2/4.
 *
 *   Other red creatures you control get +1/+1.
 *   Other white creatures you control get +1/+1.
 *   Whenever you cast a red spell, this creature deals 3 damage to target player or planeswalker.
 *   Whenever you cast a white spell, you gain 3 life.
 */
class BalefireLiegeScenarioTest : ScenarioTestBase() {

    init {
        test("pumps your other red and white creatures only") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Balefire Liege")
                .withCardOnBattlefield(1, "Savannah Lions") // white 1/1 in TestCards
                .withCardOnBattlefield(1, "Raging Goblin") // red 1/1
                .withCardOnBattlefield(1, "Grizzly Bears") // green 2/2
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val lions = game.findPermanents("Savannah Lions")
            val myLions = lions.single { it in game.state.getBattlefield(game.player1Id) }
            val theirLions = lions.single { it in game.state.getBattlefield(game.player2Id) }

            projected.getPower(myLions) shouldBe 2
            projected.getToughness(myLions) shouldBe 2
            projected.getPower(game.findPermanent("Raging Goblin")!!) shouldBe 2
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
            projected.getPower(theirLions) shouldBe 1
            withClue("\"other\" — the Liege doesn't pump itself") {
                projected.getPower(game.findPermanent("Balefire Liege")!!) shouldBe 2
                projected.getToughness(game.findPermanent("Balefire Liege")!!) shouldBe 4
            }
        }

        test("casting a red spell deals 3 to the target player") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Balefire Liege")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            if (game.getPendingDecision() !is ChooseTargetsDecision) game.resolveStack()
            (game.getPendingDecision() is ChooseTargetsDecision) shouldBe true
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            withClue("3 from the Liege's trigger plus 3 from the Bolt") {
                game.getLifeTotal(2) shouldBe 14
            }
            game.getLifeTotal(1) shouldBe 20
        }

        test("casting a white spell gains you 3 life") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Balefire Liege")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Holy Day")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Holy Day").error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 23
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
