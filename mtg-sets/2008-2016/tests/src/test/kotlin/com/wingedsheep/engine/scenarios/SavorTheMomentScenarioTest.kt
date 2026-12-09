package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Savor the Moment (SHM #50) — {1}{U}{U} Sorcery.
 * "Take an extra turn after this one. Skip the untap step of that turn."
 *
 * The Islands tapped to cast it stay tapped through the extra turn (its untap step is skipped) and
 * untap on the caster's next regular turn.
 */
class SavorTheMomentScenarioTest : ScenarioTestBase() {

    init {
        test("the extra turn skips its untap step, so the lands tapped for the spell stay tapped") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Savor the Moment")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Island").withCardInLibrary(1, "Island").withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island").withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Savor the Moment").error shouldBe null
            game.resolveStack()
            withClue("Savor the Moment resolves to the graveyard") {
                game.isInGraveyard(1, "Savor the Moment") shouldBe true
            }

            fun tappedIslands() = game.findAllPermanents("Island")
                .count { game.state.getEntity(it)!!.has<TappedComponent>() }
            tappedIslands() shouldBe 3

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("Player 1 takes the extra turn, and its skipped untap step leaves the Islands tapped") {
                game.state.activePlayerId shouldBe game.player1Id
                game.state.isExtraTurn shouldBe true
                tappedIslands() shouldBe 3
            }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player2Id
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("Player 1's next regular turn untaps normally") {
                game.state.activePlayerId shouldBe game.player1Id
                tappedIslands() shouldBe 0
            }
        }
    }
}
