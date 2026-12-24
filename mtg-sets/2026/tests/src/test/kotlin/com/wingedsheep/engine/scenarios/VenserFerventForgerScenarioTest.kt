package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VenserFerventForgerScenarioTest : ScenarioTestBase() {

    init {
        test("two hasty copies are sacrificed while the original survives") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Venser, Fervent Forger")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Venser, Fervent Forger").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val mode = game.state.pendingDecision
            if (mode is ChooseOptionDecision) {
                val index = mode.options.indexOfFirst { it.contains("token", ignoreCase = true) }
                game.submitDecision(OptionChosenResponse(mode.id, index)).error shouldBe null
            }
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(giant)).error shouldBe null
            game.resolveStack()
            val copies = game.findPermanents("Hill Giant").filter { it != giant }
            copies.size shouldBe 2
            copies.all { game.state.projectedState.hasKeyword(it, Keyword.HASTE) } shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            val order = game.state.pendingDecision
            if (order is OrderTriggersDecision) {
                game.submitDecision(TriggerOrderResponse(order.id, order.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()

            game.findPermanents("Hill Giant") shouldBe listOf(giant)
        }
    }
}
