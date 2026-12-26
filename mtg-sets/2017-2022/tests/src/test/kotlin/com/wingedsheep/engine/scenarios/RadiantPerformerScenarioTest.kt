package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RadiantPerformerScenarioTest : ScenarioTestBase() {
    init {
        test("a spell aimed at a player is copied for each other legal player and creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Radiant Performer")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            val spell = game.state.stack.single()
            game.castSpell(1, "Radiant Performer").error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(spell)).error shouldBe null
                game.resolveStack()
            }
            // The other player and the Bears each get a copy; you order them (CR 707.10d).
            val order = game.getPendingDecision() as OrderObjectsDecision
            order.playerId shouldBe game.player1Id
            game.submitDecision(OrderedResponse(order.id, order.objects)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 17
            game.isInGraveyard(1, "Radiant Performer") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
