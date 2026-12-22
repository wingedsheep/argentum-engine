package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "You choose a card revealed this way. That player puts the chosen card on the bottom of their
 * library" (Psychotic Episode): the AI takes the opponent's best card away, not the worst one a
 * "bottom of library" pick of its own (a scry) would send down.
 */
class HandOrLibraryTopPickAiTest : ScenarioTestBase() {

    init {
        test("the AI bottoms the opponent's best card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Psychotic Episode")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(2, "Forest")
                .withCardInHand(2, "Shivan Dragon")
                .withLandsOnBattlefield(2, "Mountain", 6)
                .apply { repeat(6) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Forest") } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            game.castSpellTargetingPlayer(1, "Psychotic Episode", 2).error shouldBe null

            var guard = 0
            while (guard++ < 20) {
                val decision = game.state.pendingDecision
                if (decision != null) {
                    game.execute(SubmitDecision(decision.playerId, ai.respondToDecision(game.state, decision))).error shouldBe null
                } else if (game.state.stack.isEmpty()) break
                else game.resolveStack()
            }

            withClue("the Dragon is gone from the hand, the Forest stays") {
                game.isInHand(2, "Shivan Dragon") shouldBe false
                game.isInHand(2, "Forest") shouldBe true
            }
        }
    }
}
