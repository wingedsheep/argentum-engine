package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Sphinx Sovereign (ALA #196) — {4}{W}{U}{U}{B} Artifact Creature — Sphinx 6/6, Flying.
 *
 * "At the beginning of your end step, you gain 3 life if this creature is untapped. Otherwise,
 * each opponent loses 3 life."
 *
 * Ruling (2008-10-01): the tapped status is checked as the ability resolves; if the Sphinx has
 * left the battlefield by then, its tapped status as it last existed there is used.
 */
class SphinxSovereignScenarioTest : ScenarioTestBase() {

    private fun game(tapped: Boolean, withUnsummon: Boolean = false): TestGame {
        var b = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(1, "Sphinx Sovereign", tapped = tapped)
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        if (withUnsummon) {
            b = b.withCardInHand(1, "Unsummon").withLandsOnBattlefield(1, "Island", 1)
        }
        return b.build()
    }

    init {
        test("untapped at end step: you gain 3 life") {
            val game = game(tapped = false)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 23
            game.getLifeTotal(2) shouldBe 20
        }

        test("tapped at end step: each opponent loses 3 life") {
            val game = game(tapped = true)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
        }

        test("leaves the battlefield tapped with the trigger on the stack: last-known tapped status drains") {
            val game = game(tapped = true, withUnsummon = true)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.stack.size shouldBe 1
            val sphinx = game.findPermanent("Sphinx Sovereign")!!
            game.castSpell(1, "Unsummon", sphinx).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Sphinx Sovereign") shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
        }

        test("leaves the battlefield untapped with the trigger on the stack: last-known untapped status gains") {
            val game = game(tapped = false, withUnsummon = true)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.stack.size shouldBe 1
            val sphinx = game.findPermanent("Sphinx Sovereign")!!
            game.castSpell(1, "Unsummon", sphinx).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Sphinx Sovereign") shouldBe true
            game.getLifeTotal(1) shouldBe 23
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
