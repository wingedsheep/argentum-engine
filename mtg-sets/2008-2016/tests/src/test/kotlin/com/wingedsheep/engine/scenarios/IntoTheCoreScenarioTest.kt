package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Into the Core (MBS #67) — {2}{R}{R} Instant.
 *
 * "Exile two target artifacts."
 */
class IntoTheCoreScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Into the Core")
        .withCardOnBattlefield(2, "Memnite")
        .withCardOnBattlefield(2, "Darksteel Relic")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Into the Core") {
            test("exiles both target artifacts, even an indestructible one") {
                val game = board()
                val spell = game.findCardsInHand(1, "Into the Core").single()
                val memnite = game.findPermanent("Memnite")!!
                val relic = game.findPermanent("Darksteel Relic")!!

                game.execute(
                    CastSpell(
                        game.player1Id,
                        spell,
                        listOf(ChosenTarget.Permanent(memnite), ChosenTarget.Permanent(relic))
                    )
                ).error shouldBe null
                game.resolveStack()

                withClue("both artifacts are in exile") {
                    game.isInExile(2, "Memnite") shouldBe true
                    game.isInExile(2, "Darksteel Relic") shouldBe true
                }
            }

            test("a non-artifact creature can't be targeted") {
                val game = board()
                val spell = game.findCardsInHand(1, "Into the Core").single()
                val memnite = game.findPermanent("Memnite")!!
                val bears = game.findPermanent("Grizzly Bears")!!

                game.execute(
                    CastSpell(
                        game.player1Id,
                        spell,
                        listOf(ChosenTarget.Permanent(memnite), ChosenTarget.Permanent(bears))
                    )
                ).error shouldNotBe null
            }
        }
    }
}
