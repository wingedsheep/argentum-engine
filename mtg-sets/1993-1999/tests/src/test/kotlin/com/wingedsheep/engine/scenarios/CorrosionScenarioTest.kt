package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CorrosionScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent gets rust counters, then the mana value check covers both sides") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Corrosion")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withCardOnBattlefield(2, "Black Lotus")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(1, "Arcane Signet")
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            while (game.hasPendingDecision()) {
                when (val decision = game.getPendingDecision()) {
                    is OrderTriggersDecision ->
                        game.submitDecision(TriggerOrderResponse(decision.id, decision.triggers.indices.toList())).error shouldBe null
                    is ChooseTargetsDecision -> game.selectTargets(listOf(game.player1Id)).error shouldBe null
                    is YesNoDecision -> game.answerYesNo(true).error shouldBe null
                    else -> error("Unexpected upkeep decision: $decision")
                }
                game.resolveStack()
            }

            game.isInGraveyard(1, "Sol Ring") shouldBe true
            game.isInGraveyard(2, "Black Lotus") shouldBe true
            val signet = game.findPermanent("Arcane Signet")!!
            game.state.getEntity(signet)?.get<CountersComponent>()?.getCount(CounterType.RUST) shouldBe 1
        }
    }
}
