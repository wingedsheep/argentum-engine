package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Emerge Unscathed (ROE #20) — {W} Instant.
 *
 * "Target creature you control gains protection from the color of your choice until end of turn.
 * Rebound"
 */
class EmergeUnscathedScenarioTest : ScenarioTestBase() {

    init {
        context("Emerge Unscathed") {

            test("grants protection from the chosen color and rebounds into exile") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Emerge Unscathed")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Emerge Unscathed", bears).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseColorDecision>()
                game.submitDecision(ColorChosenResponse(decision.id, Color.BLACK)).error shouldBe null
                game.resolveStack()

                val projected = game.state.projectedState
                projected.hasKeyword(bears, "PROTECTION_FROM_BLACK") shouldBe true
                projected.hasKeyword(bears, "PROTECTION_FROM_RED") shouldBe false
                withClue("cast from hand, rebound exiles it instead of putting it in the graveyard") {
                    game.isInExile(1, "Emerge Unscathed") shouldBe true
                    game.isInGraveyard(1, "Emerge Unscathed") shouldBe false
                }
            }

            test("an opponent's creature is not a legal target") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Emerge Unscathed")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Emerge Unscathed", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            }
        }
    }
}
