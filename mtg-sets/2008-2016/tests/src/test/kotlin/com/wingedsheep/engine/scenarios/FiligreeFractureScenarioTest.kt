package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Filigree Fracture (CON #82) — "Destroy target artifact or enchantment. If that permanent was blue
 * or black, draw a card."
 *
 * The colour is read as the permanent last existed on the battlefield: a blue enchantment draws a
 * card, a white enchantment or a colourless artifact doesn't.
 */
class FiligreeFractureScenarioTest : ScenarioTestBase() {

    init {
        fun board(victim: String) = scenario()
            .withPlayers("Alice", "Bob")
            .withCardInHand(1, "Filigree Fracture")
            .withLandsOnBattlefield(1, "Forest", 3)
            .withCardOnBattlefield(2, victim)
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        context("Filigree Fracture") {

            test("destroying a blue enchantment draws a card") {
                val game = board("Telepathy")
                val target = game.findPermanent("Telepathy")!!

                game.castSpell(1, "Filigree Fracture", target).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Telepathy") shouldBe true
                game.handSize(1) shouldBe 1
            }

            test("destroying a white enchantment draws nothing") {
                val game = board("Glorious Anthem")
                val target = game.findPermanent("Glorious Anthem")!!

                game.castSpell(1, "Filigree Fracture", target).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Glorious Anthem") shouldBe true
                game.handSize(1) shouldBe 0
            }

            test("destroying a colourless artifact draws nothing") {
                val game = board("Bone Saw")
                val target = game.findPermanent("Bone Saw")!!

                game.castSpell(1, "Filigree Fracture", target).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Bone Saw") shouldBe true
                game.handSize(1) shouldBe 0
            }
        }
    }
}
