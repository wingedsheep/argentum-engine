package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CallForthTheTempestScenarioTest : ScenarioTestBase() {

    init {
        test("two separate cascades precede the damage and only other spells count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Call Forth the Tempest")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Walking Corpse")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Call Forth the Tempest").error shouldBe null
            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList())).error shouldBe null
            }
            game.state.stack.size shouldBe 3
            game.resolveStack()
            game.isInGraveyard(2, "Walking Corpse") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
