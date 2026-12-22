package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class EyeOfSingularityScenarioTest : ScenarioTestBase() {

    init {
        test("entry sweeps duplicate names across controllers and later arrivals keep the new permanent") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Eye of Singularity")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .build()

            game.castSpell(1, "Eye of Singularity").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.findPermanents("Mountain").size shouldBe 4
            game.isOnBattlefield("Hill Giant") shouldBe true

            game.castSpell(1, "Hill Giant").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanents("Hill Giant").size shouldBe 1
        }

        test("two identical tokens entering together destroy each other even after the first disappears") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Eye of Singularity")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            val tokens = game.resolveStack().flatMap { it.events }.filterIsInstance<ZoneChangeEvent>()
                .filter { it.fromZone == null && it.toZone == Zone.BATTLEFIELD }
                .map { it.entityId }
            tokens.size shouldBe 2
            val order = game.getPendingDecision() as? OrderTriggersDecision
            if (order != null) {
                game.submitDecision(TriggerOrderResponse(order.id, order.triggers.indices.toList())).error shouldBe null
                game.resolveStack()
            }
            tokens.none { it in game.state.getBattlefield() } shouldBe true
        }
    }
}
