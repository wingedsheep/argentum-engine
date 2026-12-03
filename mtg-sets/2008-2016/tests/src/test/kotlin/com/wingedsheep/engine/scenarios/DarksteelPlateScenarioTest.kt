package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Darksteel Plate (MBS #104) — {3} Artifact — Equipment.
 *
 * "Indestructible / Equipped creature has indestructible. / Equip {2}"
 */
class DarksteelPlateScenarioTest : ScenarioTestBase() {

    init {
        context("Darksteel Plate") {
            test("the equipped creature survives a destroy spell") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Darksteel Plate", "Grizzly Bears")
                    .withCardInHand(2, "Doom Blade")
                    .withLandsOnBattlefield(2, "Swamp", 2)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.hasKeyword(bears, Keyword.INDESTRUCTIBLE) shouldBe true

                game.castSpell(2, "Doom Blade", bears).error shouldBe null
                game.resolveStack()

                withClue("indestructible Grizzly Bears is not destroyed") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
            }

            test("the Plate itself is indestructible") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Darksteel Plate")
                    .withCardInHand(2, "Shatter")
                    .withLandsOnBattlefield(2, "Mountain", 2)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(2, "Shatter", game.findPermanent("Darksteel Plate")!!).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Darksteel Plate") shouldBe true
            }
        }
    }
}
