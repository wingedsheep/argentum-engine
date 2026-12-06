package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Not of This World (ROE #8) — {7} Kindred Instant — Eldrazi.
 *
 *   Counter target spell or ability that targets a permanent you control.
 *   This spell costs {7} less to cast if it targets a spell or ability that targets a creature you
 *   control with power 7 or greater.
 *
 * The discount is keyed on what the *targeted* spell targets: protecting an 8/8 is free, protecting
 * a 2/2 costs the full {7}.
 */
class NotOfThisWorldScenarioTest : ScenarioTestBase() {

    init {
        test("free when the targeted spell targets your creature with power 7 or greater") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Not of This World")
                .withCardOnBattlefield(1, "Ulamog's Crusher")
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val crusher = game.findPermanent("Ulamog's Crusher")!!
            game.castSpell(2, "Doom Blade", crusher).error shouldBe null
            game.passPriority()

            withClue("Not of This World costs {0} with no lands") {
                game.castSpellTargetingStackSpell(1, "Not of This World", "Doom Blade").error shouldBe null
            }
            game.resolveStack()

            withClue("Doom Blade was countered, so the Crusher survives") {
                game.isOnBattlefield("Ulamog's Crusher") shouldBe true
                game.isInGraveyard(2, "Doom Blade") shouldBe true
                game.isInGraveyard(1, "Not of This World") shouldBe true
            }
        }

        test("full {7} when the targeted spell targets a smaller creature you control") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Not of This World")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(2, "Doom Blade", bears).error shouldBe null
            game.passPriority()

            withClue("six lands can't pay the undiscounted {7}") {
                game.castSpellTargetingStackSpell(1, "Not of This World", "Doom Blade").error shouldNotBe null
            }
        }
    }
}
