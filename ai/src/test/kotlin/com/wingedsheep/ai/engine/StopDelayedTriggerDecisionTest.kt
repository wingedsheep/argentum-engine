package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.pendingDelayedLifeLoss
import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The CR 116.2c special action, from the AI's side: Quenchable Fire's second 3 damage waits for the
 * caster's next upkeep "unless that player … pays {U} before that step". The evaluator prices the
 * waiting damage as life already lost ([pendingDelayedLifeLoss]), so the AI, holding an Island,
 * pays the {U} as soon as it gets priority.
 */
class StopDelayedTriggerDecisionTest : ScenarioTestBase() {

    private fun quenched(withIsland: Boolean) = scenario().withPlayers()
        .withTurnNumber(6)
        .withCardInHand(2, "Quenchable Fire")
        .withLandsOnBattlefield(2, "Mountain", 4)
        .apply { if (withIsland) withLandsOnBattlefield(1, "Island", 1) }
        .withLandsOnBattlefield(1, "Forest", 2)
        .apply { repeat(5) { withCardInLibrary(1, "Forest"); withCardInLibrary(2, "Mountain") } }
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()
        .apply {
            castSpellTargetingPlayer(2, "Quenchable Fire", 1).error shouldBe null
            resolveStack()
            passPriority()
        }

    init {
        test("the waiting 3 damage is counted against the targeted player") {
            val game = quenched(withIsland = true)
            pendingDelayedLifeLoss(game.state, game.player1Id) shouldBe 3
            pendingDelayedLifeLoss(game.state, game.player2Id) shouldBe 0
        }

        test("holding an Island, the AI pays {U} to stop the delayed damage") {
            val game = quenched(withIsland = true)
            game.state.priorityPlayerId shouldBe game.player1Id
            AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
                .shouldBeInstanceOf<StopDelayedTrigger>()
        }
    }
}
