package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Peace Strider (MBS #119) — {4} Artifact Creature — Construct, 3/3.
 *
 * "When this creature enters, you gain 3 life."
 */
class PeaceStriderScenarioTest : ScenarioTestBase() {

    init {
        context("Peace Strider") {
            test("entering the battlefield gains its controller 3 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Peace Strider")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Peace Strider")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isOnBattlefield("Peace Strider") shouldBe true
                game.getLifeTotal(1) shouldBe 23
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
