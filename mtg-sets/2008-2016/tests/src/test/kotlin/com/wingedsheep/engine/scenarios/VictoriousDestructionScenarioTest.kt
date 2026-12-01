package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Victorious Destruction (NPH #99) — {4}{R} Sorcery.
 *
 *   Destroy target artifact or land. Its controller loses 1 life.
 */
class VictoriousDestructionScenarioTest : ScenarioTestBase() {
    init {
        context("Victorious Destruction") {
            test("destroys a land and its controller loses 1 life") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Victorious Destruction")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withCardOnBattlefield(2, "Forest")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val forest = game.findPermanent("Forest")!!
                game.castSpell(1, "Victorious Destruction", forest).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Forest") shouldBe true
                game.getLifeTotal(2) shouldBe 19
                game.getLifeTotal(1) shouldBe 20
            }

            test("can't target a creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Victorious Destruction")
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                (game.castSpell(1, "Victorious Destruction", bears).error != null) shouldBe true
            }
        }
    }
}
