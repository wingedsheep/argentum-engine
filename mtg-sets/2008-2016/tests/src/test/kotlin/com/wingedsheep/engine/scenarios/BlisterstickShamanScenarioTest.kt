package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Blisterstick Shaman (MBS #58) — {2}{R} Creature — Goblin Shaman, 2/1.
 *
 * "When this creature enters, it deals 1 damage to any target."
 */
class BlisterstickShamanScenarioTest : ScenarioTestBase() {

    init {
        context("Blisterstick Shaman") {
            test("entering deals 1 damage to the chosen player") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Blisterstick Shaman")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Blisterstick Shaman").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Blisterstick Shaman") shouldBe true
                game.getLifeTotal(2) shouldBe 19
            }

            test("entering can kill a 1-toughness creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Blisterstick Shaman")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardOnBattlefield(2, "Memnite")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val memnite = game.findPermanent("Memnite")!!
                game.castSpell(1, "Blisterstick Shaman").error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(memnite)).error shouldBe null
                game.resolveStack()

                withClue("1 damage destroys the 1/1 Memnite") {
                    game.isInGraveyard(2, "Memnite") shouldBe true
                }
            }
        }
    }
}
