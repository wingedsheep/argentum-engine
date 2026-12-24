package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class PartnerSearchReadingAiTest : ScenarioTestBase() {
    init {
        test("the controller chooses itself to search for its partner") {
            val name = "Brallin, Skyshark Rider"
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(1, name)
                .withCardInLibrary(1, "Shabraz, the Skyshark")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpell(1, name).error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            val response = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .respondToDecision(game.state, decision).shouldBeInstanceOf<TargetsResponse>()
            withClue("the chosen player gets the card from their own library") {
                response.selectedTargets.values.flatten() shouldBe listOf(game.player1Id)
                TargetSelection.decisionPolarities(game.state, decision, IntentCatalog.of(cardRegistry)) shouldBe
                    mapOf(0 to TargetPolarity.BENEFICIAL)
            }
        }
    }
}
