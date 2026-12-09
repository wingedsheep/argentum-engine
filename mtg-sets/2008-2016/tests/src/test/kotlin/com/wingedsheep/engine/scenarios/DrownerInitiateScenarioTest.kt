package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Drowner Initiate (SHM #36) — {U} Creature — Merfolk Wizard 1/1.
 * "Whenever a player casts a blue spell, you may pay {1}. If you do, target player mills two cards."
 */
class DrownerInitiateScenarioTest : ScenarioTestBase() {

    init {
        fun game(spellCaster: Int, spell: String): TestGame {
            var builder = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Drowner Initiate")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInHand(spellCaster, spell)
                .withLandsOnBattlefield(2, "Island", 2)
                .withLandsOnBattlefield(2, "Forest", 2)
                .withActivePlayer(spellCaster)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(5) { builder = builder.withCardInLibrary(2, "Grizzly Bears") }
            return builder.build()
        }

        fun TestGame.targetOpponentIfAsked() {
            if (getPendingDecision() is ChooseTargetsDecision) selectTargets(listOf(player2Id)).error shouldBe null
        }

        test("an opponent's blue spell lets the Initiate's controller pay {1} to mill a target player for two") {
            val game = game(spellCaster = 2, spell = "Coral Merfolk")
            game.castSpell(2, "Coral Merfolk").error shouldBe null
            game.targetOpponentIfAsked()
            game.resolveStack()

            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true)
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.librarySize(2) shouldBe 3
            game.graveyardSize(2) shouldBe 2
        }

        test("declining the payment mills nothing") {
            val game = game(spellCaster = 1, spell = "Coral Merfolk")
            game.castSpell(1, "Coral Merfolk").error shouldBe null
            game.targetOpponentIfAsked()
            game.resolveStack()

            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(false)
            game.resolveStack()

            game.librarySize(2) shouldBe 5
        }

        test("a nonblue spell doesn't trigger it") {
            val game = game(spellCaster = 2, spell = "Grizzly Bears")
            game.castSpell(2, "Grizzly Bears").error shouldBe null
            withClue("no trigger, so no target or payment prompt") {
                game.getPendingDecision() shouldBe null
            }
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.librarySize(2) shouldBe 5
        }
    }
}
