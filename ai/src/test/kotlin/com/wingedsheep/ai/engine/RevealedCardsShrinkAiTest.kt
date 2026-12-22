package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "You may reveal X black cards in your hand. If you do, target creature gets -X/-X until end of
 * turn" (Nightshade Assassin): X is how many cards a pipeline step picked, a count that can't be
 * negative, so the shrink is removal aimed at an opponent's creature. Read as an unknown number,
 * neither the target nor the ability meant anything.
 */
class RevealedCardsShrinkAiTest : ScenarioTestBase() {

    init {
        test("a shrink counted off the cards revealed reads as removal") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Nightshade Assassin")!!).tags shouldContain IntentTag.REMOVAL
        }

        test("the AI aims the shrink at the opponent's creature and reveals enough cards to kill it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Nightshade Assassin")
                .withCardInHand(1, "Dark Banishing")
                .withCardInHand(1, "Terror")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .apply { repeat(6) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Forest") } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            game.castSpell(1, "Nightshade Assassin").error shouldBe null

            var guard = 0
            while (guard++ < 20) {
                val decision = game.state.pendingDecision
                if (decision != null) {
                    game.execute(SubmitDecision(decision.playerId, ai.respondToDecision(game.state, decision))).error shouldBe null
                } else if (game.state.stack.isEmpty()) break
                else game.resolveStack()
            }

            withClue("two black cards revealed: -2/-2 on the Bears, not on our own Giant") {
                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isOnBattlefield("Hill Giant") shouldBe true
                game.isOnBattlefield("Nightshade Assassin") shouldBe true
            }
        }
    }
}
