package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Platinum Emperion (SOM #193) — {8} Artifact Creature — Golem 8/8.
 *
 *   Your life total can't change. (You can't gain or lose life. You can't pay any amount of life
 *   except 0.)
 *
 * The rules matrix of the loss half lives in the engine's `PlayersCantLoseLifeTest`; this pins the
 * card: its controller neither loses nor gains life, can't pay life for an alternative cost, and
 * its opponent's life total is untouched by it.
 */
class PlatinumEmperionScenarioTest : ScenarioTestBase() {

    init {
        test("damage and life loss don't lower its controller's life total") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Platinum Emperion")
                .withCardInHand(1, "Sign in Blood")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val handBefore = game.handSize(1)
            game.castSpellTargetingPlayer(1, "Sign in Blood", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            withClue("the draw still happens — only the life loss is stopped") {
                game.handSize(1) shouldBe handBefore - 1 + 2
            }

            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
        }

        test("its controller gains no life, while the opponent still can") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Platinum Emperion")
                .withCardInHand(1, "Revitalize")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInHand(2, "Revitalize")
                .withLandsOnBattlefield(2, "Plains", 2)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Revitalize").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20

            game.passPriority()
            game.castSpell(2, "Revitalize").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 23
        }

        test("its controller can't pay life for an alternative cost") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Platinum Emperion")
                .withCardInHand(1, "Snuff Out")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpellWithAlternativeCost(1, "Snuff Out", bears).error shouldNotBe null
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
