package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Search your library for a Forest card, put it onto the battlefield tapped under target player's
 * control" (Yavimaya Dryad): the found land is a gift to the player named, so we name ourselves.
 */
class YavimayaDryadReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("a searched land put under target player's control reads as a gift to that player") {
            val dryad = cardRegistry.requireCard("Yavimaya Dryad")
            val trigger = dryad.script.triggeredAbilities.single()
            intents.effectTargetPolarities(trigger.effect, trigger.allTargetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(dryad).readFully shouldBe true
        }

        test("the AI gives itself the Forest") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Yavimaya Dryad")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.castSpell(1, "Yavimaya Dryad").error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision
            decision.shouldBeInstanceOf<ChooseTargetsDecision>()

            val response = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .respondToDecision(game.state, decision)

            response.shouldBeInstanceOf<TargetsResponse>()
            response.selectedTargets.values.flatten() shouldBe listOf(game.player1Id)
        }
    }
}
