package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * "Target creature blocks target creature this turn if able" (`ForceBlockEffect` with both creatures
 * targeted): the forced blocker is the opponent's, the attacker it must meet is ours.
 */
class ForceBlockAttackerSlotAiTest : ScenarioTestBase() {
    init {
        test("Rimehorn Aurochs drags their creature into our best attacker, not into another of theirs") {
            val rimehorn = cardRegistry.requireCard("Rimehorn Aurochs")
            TargetPolarityAnalyzer.forAbility(rimehorn, rimehorn.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)
            for (name in listOf("Rimehorn Aurochs", "Hunt Down")) {
                withClue(name) { AiReadingAudit.audit(cardRegistry.requireCard(name)).shouldBeEmpty() }
            }

            val game = scenario().withPlayers().withActivePlayer(1)
                .withLandsOnBattlefield(1, "Snow-Covered Forest", 3)
                .withCardOnBattlefield(1, "Rimehorn Aurochs")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? ActivateAbility)?.sourceId == game.findPermanent("Rimehorn Aurochs") }
            val aimed = TargetSelection.fillHeuristically(
                game.state, action, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as ActivateAbility
            aimed.targets shouldBe listOf("Serra Angel", "Craw Wurm").map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
        }
    }
}
