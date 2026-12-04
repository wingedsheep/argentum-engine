package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Any number of target players each gain 6 life" (Hunters' Feast): a loop over the targets
 * (`ForEachTarget`) that names each one as `PlayerRef(ContextPlayer(0))`. The life gain is a gift
 * to the player it names, so the slot reads BENEFICIAL — and an optional slot of known polarity
 * leaves the opponent out. Unread, the slot was UNKNOWN and the AI fed the opponent 6 life too.
 */
class ForEachTargetPlayerLifeReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("life gain for each target player reads as a gift") {
            val feast = cardRegistry.requireCard("Hunters' Feast")
            TargetPolarityAnalyzer.forSpell(feast) shouldBe listOf(TargetPolarity.BENEFICIAL)
            withClue("${AiReadingAudit.read(feast)}") { AiReadingAudit.read(feast).readFully shouldBe true }
        }

        test("Hunters' Feast targets only its caster") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardInHand(1, "Hunters' Feast")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id).first { action ->
                (action.action as? CastSpell)?.let { game.state.getEntity(it.cardId)?.get<CardComponent>()?.name } == "Hunters' Feast"
            }

            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = intents, polarityFromEffect = true,
            ) as CastSpell

            filled.targets.map { it.toEntityId() } shouldBe listOf(game.player1Id)
        }
    }
}
