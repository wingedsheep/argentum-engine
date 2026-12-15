package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Kavu Predator — {1}{G} 2/2 trample: "Whenever an opponent gains life, put that many +1/+1
 * counters on this creature." Only an opponent's life gain counts, and "that many" is the amount
 * of the triggering event.
 */
class KavuPredatorScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent gaining 4 life puts four +1/+1 counters on it") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kavu Predator")
                .withCardInHand(2, "Sacred Nectar")
                .withLandsOnBattlefield(2, "Plains", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Sacred Nectar").error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 24
            val kavu = game.findPermanent("Kavu Predator")!!
            game.state.projectedState.getPower(kavu) shouldBe 6
            game.state.projectedState.getToughness(kavu) shouldBe 6
        }

        test("its controller gaining life does not trigger it") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kavu Predator")
                .withCardInHand(1, "Sacred Nectar")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sacred Nectar").error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 24
            val kavu = game.findPermanent("Kavu Predator")!!
            game.state.projectedState.getPower(kavu) shouldBe 2
            game.state.projectedState.getToughness(kavu) shouldBe 2
        }
    }
}
