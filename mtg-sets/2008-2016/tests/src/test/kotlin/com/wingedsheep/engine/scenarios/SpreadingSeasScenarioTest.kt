package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spreading Seas (ZEN #70) — {1}{U} Enchantment — Aura.
 *
 *   Enchant land
 *   When this Aura enters, draw a card.
 *   Enchanted land is an Island.
 *
 * CR 305.7: the land loses its other land types and the abilities printed on it, and taps for {U}.
 */
class SpreadingSeasScenarioTest : ScenarioTestBase() {
    init {
        test("draws a card and turns a nonbasic land into an Island without its printed abilities") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Spreading Seas")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Treetop Village")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val village = game.findPermanent("Treetop Village")!!
            val handBefore = game.handSize(1)

            game.castSpell(1, "Spreading Seas", village).error shouldBe null
            game.resolveStack()

            withClue("the enters trigger draws a card (Spreading Seas left the hand, one card came in)") {
                game.handSize(1) shouldBe handBefore
            }
            val projected = game.state.projectedState
            withClue("the land is an Island and nothing else") {
                projected.getSubtypes(village) shouldBe setOf("Island")
            }
            withClue("Treetop Village's printed abilities are gone") {
                projected.hasLostAllAbilities(village) shouldBe true
            }
            withClue("it still taps for blue through the Island type") {
                projected.hasBasicLandTypesSetByEffect(village) shouldBe true
            }
        }
    }
}
