package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Angelic Chorus (USG #3) — {3}{W}{W} Enchantment.
 *
 * "Whenever a creature you control enters, you gain life equal to its toughness."
 *
 * Proves the life gain reads the entering creature's toughness (not its power), and that an
 * opponent's creature entering does nothing.
 */
class AngelicChorusScenarioTest : ScenarioTestBase() {

    init {
        context("Angelic Chorus") {

            test("a creature you control entering gains life equal to its toughness") {
                // Yotian Soldier is a 1/4: the gain is 4, not 1.
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Angelic Chorus")
                    .withCardInHand(1, "Yotian Soldier")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withLifeTotal(1, 20)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Yotian Soldier").error shouldBe null
                game.resolveStack()

                withClue("Yotian Soldier is on the battlefield") { game.isOnBattlefield("Yotian Soldier") shouldBe true }
                withClue("Gained 4 life (its toughness)") { game.getLifeTotal(1) shouldBe 24 }
            }

            test("an opponent's creature entering gains nothing") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Angelic Chorus")
                    .withCardInHand(2, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withLifeTotal(1, 20)
                    .withLifeTotal(2, 20)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(2, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.getLifeTotal(1) shouldBe 20
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
