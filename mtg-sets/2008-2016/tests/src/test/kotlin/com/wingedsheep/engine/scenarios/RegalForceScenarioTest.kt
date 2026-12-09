package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Regal Force (EVE #74) — {4}{G}{G}{G} Creature — Elemental 5/5.
 *
 *   When this creature enters, draw a card for each green creature you control.
 *
 * Counts only green creatures you control, including Regal Force itself: a white creature of
 * yours and a green creature of the opponent's don't add draws.
 */
class RegalForceScenarioTest : ScenarioTestBase() {

    init {
        test("draws one card per green creature you control, itself included") {
            val builder = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Regal Force")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Centaur Courser")
            repeat(6) { builder.withCardInLibrary(1, "Forest") }
            val game = builder
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Regal Force").error shouldBe null
            game.resolveStack()

            withClue("Bears, Elves and Regal Force are green: 3 cards; Lions and the opponent's Courser don't count") {
                game.handSize(1) shouldBe 3
                game.librarySize(1) shouldBe 3
            }
        }
    }
}
