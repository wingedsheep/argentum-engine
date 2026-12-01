package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vulshok Refugee (NPH #101) — {1}{R}{R} Creature — Human Warrior, 3/2.
 *
 *   Protection from red
 */
class VulshokRefugeeScenarioTest : ScenarioTestBase() {
    init {
        context("Vulshok Refugee") {
            test("can't be targeted by a red spell") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(2, "Vulshok Refugee")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val refugee = game.findPermanent("Vulshok Refugee")!!
                val cast = game.castSpell(1, "Lightning Bolt", refugee)
                withClue("protection from red makes it an illegal target") { (cast.error != null) shouldBe true }
                game.isOnBattlefield("Vulshok Refugee") shouldBe true
            }
        }
    }
}
