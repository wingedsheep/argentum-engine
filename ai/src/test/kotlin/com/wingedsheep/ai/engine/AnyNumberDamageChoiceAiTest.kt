package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Any number" choices (Volcano Hellion's "it deals an amount of damage of your choice to you and
 * target creature") come with an unbounded range. The AI used to try only the bounds and the
 * midpoint — 0 or an amount that kills itself — so it always chose 0 and the Hellion never removed
 * anything. It now also tries the small numbers one by one, and picks exactly the target's toughness.
 */
class AnyNumberDamageChoiceAiTest : ScenarioTestBase() {

    init {
        test("Volcano Hellion's enters trigger deals exactly enough to kill the opponent's creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Volcano Hellion")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val hellion = game.findCardsInHand(1, "Volcano Hellion").single()
            game.execute(CastSpell(game.player1Id, hellion)).error shouldBe null
            game.resolveStack()

            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            val answers = mutableListOf<String>()
            var guard = 0
            while (guard++ < 20) {
                val decision = game.state.pendingDecision
                if (decision?.playerId == game.player1Id) {
                    val response = ai.respondToDecision(game.state, decision)
                    answers += "$decision -> $response"
                    game.execute(SubmitDecision(game.player1Id, response)).error shouldBe null
                } else if (decision == null && game.state.stack.isNotEmpty()) {
                    game.passPriority().error shouldBe null
                } else break
            }

            withClue(answers.joinToString("\n")) {
                game.state.getZone(game.player2Id, Zone.GRAVEYARD).contains(giant) shouldBe true
                game.getLifeTotal(1) shouldBe 17
            }
        }
    }
}
