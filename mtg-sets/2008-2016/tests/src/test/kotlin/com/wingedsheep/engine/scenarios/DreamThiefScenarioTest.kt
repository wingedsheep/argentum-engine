package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dream Thief (EVE #20) — {2}{U} Creature — Faerie Rogue 2/1.
 *
 *   Flying
 *   When this creature enters, draw a card if you've cast another blue spell this turn.
 *
 * The point of the test is "another": Dream Thief's own cast must not satisfy its condition.
 */
class DreamThiefScenarioTest : ScenarioTestBase() {

    init {
        test("Dream Thief alone does not count itself as another blue spell") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Dream Thief")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Dream Thief").error shouldBe null
            game.resolveStack()

            withClue("no other blue spell this turn, so no card is drawn") {
                game.handSize(1) shouldBe 0
            }
        }

        test("draws a card after another blue spell was cast this turn") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Merfolk of the Pearl Trident")
                .withCardInHand(1, "Dream Thief")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Merfolk of the Pearl Trident").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Dream Thief").error shouldBe null
            game.resolveStack()

            withClue("the Merfolk was another blue spell, so the ETB draws") {
                game.handSize(1) shouldBe 1
            }
        }

        test("a nonblue spell does not enable the draw") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Savannah Lions")
                .withCardInHand(1, "Dream Thief")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Dream Thief").error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 0
        }
    }
}
