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
 * Quicksilver Geyser (MBS #30) — {4}{U} Instant.
 *
 * "Return up to two target nonland permanents to their owners' hands."
 */
class QuicksilverGeyserScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Quicksilver Geyser")
        .withLandsOnBattlefield(1, "Island", 5)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Darksteel Axe")
        .withCardOnBattlefield(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.geyser() = findCardsInHand(1, "Quicksilver Geyser").single()

    init {
        context("Quicksilver Geyser") {
            test("returns two nonland permanents to their owner's hand") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                val axe = game.findPermanent("Darksteel Axe")!!

                val cast = game.execute(
                    CastSpell(
                        game.player1Id,
                        game.geyser(),
                        listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(axe))
                    )
                )
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isInHand(2, "Grizzly Bears") shouldBe true
                game.isInHand(2, "Darksteel Axe") shouldBe true
                game.isOnBattlefield("Forest") shouldBe true
            }

            test("a land can't be targeted") {
                val game = board()
                val forest = game.findPermanent("Forest")!!
                val cast = game.execute(
                    CastSpell(game.player1Id, game.geyser(), listOf(ChosenTarget.Permanent(forest)))
                )
                cast.error shouldNotBe null
                game.isOnBattlefield("Forest") shouldBe true
            }
        }
    }
}
