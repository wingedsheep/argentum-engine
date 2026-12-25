package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MiragePhalanxScenarioTest : ScenarioTestBase() {
    init {
        test("both partners make hasty copies and the Phalanx copy loses soulbond") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardInHand(1, "Mirage Phalanx")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Mirage Phalanx").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears))
            val original = game.findPermanent("Mirage Phalanx")!!

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList()))
            }
            game.resolveStack()

            val copy = game.findPermanents("Mirage Phalanx").single { it != original }
            val bearCopy = game.findPermanents("Grizzly Bears").single { it != bears }
            game.state.projectedState.hasKeyword(original, Keyword.SOULBOND) shouldBe true
            game.state.projectedState.hasKeyword(copy, Keyword.SOULBOND) shouldBe false
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
            game.state.projectedState.hasKeyword(bearCopy, Keyword.HASTE) shouldBe true
            game.hasPendingDecision() shouldBe false
        }
    }
}
