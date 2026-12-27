package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** "Choose a creature you control … that opponent gains control of that creature" (Risky Move). */
class GivenAwayPickAiTest : ScenarioTestBase() {
    init {
        test("the AI wagers its worst creature on a flip that may give it away") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Risky Move")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.ENDING, Step.END)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player2Id
            val responder = DecisionResponder(GameSimulator(cardRegistry), AIPlayer.defaultEvaluator())
            val answer = responder.respond(game.state, decision, game.player2Id).shouldBeInstanceOf<CardsSelectedResponse>()
            answer.selectedCards shouldBe listOf(game.findPermanent("Grizzly Bears"))
        }
    }
}
