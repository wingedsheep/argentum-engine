package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PromiseOfBunreiScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrifice gates the Spirits when two creatures die simultaneously") {
            val game = scenario()
                .withPlayers()
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInHand(1, "Wrath of God")
                .withCardOnBattlefield(1, "Promise of Bunrei")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList()))
            }
            game.resolveStack()
            game.isInGraveyard(1, "Promise of Bunrei") shouldBe true
            game.findPermanents("Spirit Token").size shouldBe 4
        }
    }
}
