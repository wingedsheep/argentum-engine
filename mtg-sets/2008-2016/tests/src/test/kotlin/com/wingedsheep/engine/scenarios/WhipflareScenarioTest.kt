package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Scenario tests for Whipflare (NPH #102) — {1}{R} Sorcery. */
class WhipflareScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Whipflare")
        .withCardInHand(1, "Argent Mutation")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withLandsOnBattlefield(1, "Island", 3)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(1, "Memnite")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Ornithopter")
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.damageOn(name: String): Int =
        state.getEntity(findPermanent(name)!!)?.get<DamageComponent>()?.amount ?: 0

    private fun TestGame.whipflare() {
        castSpell(1, "Whipflare").error shouldBe null
        resolveStack()
    }

    init {
        context("Whipflare") {
            test("deals 2 to each nonartifact creature on both sides, and nothing to artifact creatures or players") {
                val game = board()
                game.whipflare()

                game.damageOn("Hill Giant") shouldBe 2
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isOnBattlefield("Memnite") shouldBe true
                game.isOnBattlefield("Ornithopter") shouldBe true
                game.damageOn("Ornithopter") shouldBe 0
                game.getLifeTotal(1) shouldBe 20
                game.getLifeTotal(2) shouldBe 20
            }

            test("a creature that became an artifact is spared") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Argent Mutation", bears).error shouldBe null
                game.resolveStack()
                game.whipflare()

                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.damageOn("Grizzly Bears") shouldBe 0
                game.damageOn("Hill Giant") shouldBe 2
            }
        }
    }
}
