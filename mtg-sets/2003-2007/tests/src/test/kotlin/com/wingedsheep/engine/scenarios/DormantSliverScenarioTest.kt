package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dormant Sliver (PLC #156).
 *
 * "All Sliver creatures have defender.
 *  All Slivers have "When this permanent enters, draw a card.""
 *
 * Under test: Dormant Sliver triggers for itself, the entering Sliver's controller (not Dormant
 * Sliver's) draws, two copies are cumulative, and non-Slivers get neither ability.
 */
class DormantSliverScenarioTest : ScenarioTestBase() {

    /** [caster] has only [spell] in hand; with [dormantInPlay], player 1 already controls Dormant Sliver. */
    private fun board(caster: Int, spell: String, dormantInPlay: Boolean): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .apply { if (dormantInPlay) withCardOnBattlefield(1, "Dormant Sliver") }
        .withCardInHand(caster, spell)
        .withLandsOnBattlefield(caster, "Forest", 2)
        .withLandsOnBattlefield(caster, "Island", 2)
        .withLandsOnBattlefield(caster, "Plains", 2)
        .apply {
            repeat(3) {
                withCardInLibrary(1, "Plains")
                withCardInLibrary(2, "Plains")
            }
        }
        .withActivePlayer(caster)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castAndResolve(caster: Int, spell: String) {
        castSpell(caster, spell).error shouldBe null
        resolveStack()
    }

    private fun TestGame.hasDefender(name: String): Boolean =
        state.projectedState.hasKeyword(findPermanent(name)!!, Keyword.DEFENDER)

    init {
        test("Dormant Sliver has both of its own abilities: it enters, draws a card, and has defender") {
            val game = board(caster = 1, spell = "Dormant Sliver", dormantInPlay = false)
            game.castAndResolve(1, "Dormant Sliver")

            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 0
            game.hasDefender("Dormant Sliver") shouldBe true
        }

        test("an opponent's entering Sliver draws a card for that opponent and has defender") {
            val game = board(caster = 2, spell = "Sinew Sliver", dormantInPlay = true)
            game.castAndResolve(2, "Sinew Sliver")

            withClue("the entering Sliver's controller draws, not Dormant Sliver's") {
                game.handSize(2) shouldBe 1
                game.handSize(1) shouldBe 0
            }
            game.hasDefender("Sinew Sliver") shouldBe true
        }

        test("a second Dormant Sliver enters with two instances of the trigger and draws two cards") {
            val game = board(caster = 1, spell = "Dormant Sliver", dormantInPlay = true)
            game.castAndResolve(1, "Dormant Sliver")

            game.handSize(1) shouldBe 2
        }

        test("a non-Sliver creature draws nothing and has no defender") {
            val game = board(caster = 1, spell = "Grizzly Bears", dormantInPlay = true)
            game.castAndResolve(1, "Grizzly Bears")

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 0
            game.hasDefender("Grizzly Bears") shouldBe false
        }
    }
}
