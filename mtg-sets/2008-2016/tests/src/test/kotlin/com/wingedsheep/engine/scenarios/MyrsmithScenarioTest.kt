package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Myrsmith (SOM #16) — {1}{W} Creature — Human Artificer 2/1.
 *
 *   Whenever you cast an artifact spell, you may pay {1}. If you do, create a 1/1 colorless Myr
 *   artifact creature token.
 */
class MyrsmithScenarioTest : ScenarioTestBase() {

    init {
        context("Myrsmith") {
            test("casting an artifact and paying {1} creates a Myr token") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Myrsmith")
                    .withCardInHand(1, "Darksteel Axe")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Darksteel Axe").error shouldBe null
                game.resolveStack()
                withClue("Myrsmith offers the may-pay {1}") { game.hasPendingDecision() shouldBe true }
                game.answerYesNo(true)
                game.submitManaSourcesAutoPay()
                game.resolveStack()

                val tokens = game.findPermanents("Myr Token")
                tokens.size shouldBe 1
                val projected = game.state.projectedState
                projected.getPower(tokens.single()) shouldBe 1
                projected.getToughness(tokens.single()) shouldBe 1
                projected.hasType(tokens.single(), "ARTIFACT") shouldBe true
                game.isOnBattlefield("Darksteel Axe") shouldBe true
            }

            test("declining to pay creates no token") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Myrsmith")
                    .withCardInHand(1, "Darksteel Axe")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Darksteel Axe").error shouldBe null
                game.resolveStack()
                game.answerYesNo(false)
                game.resolveStack()

                game.findPermanents("Myr Token").size shouldBe 0
            }
        }
    }
}
