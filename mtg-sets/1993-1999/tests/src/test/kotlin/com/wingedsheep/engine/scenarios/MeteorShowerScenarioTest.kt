package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MeteorShowerScenarioTest : ScenarioTestBase() {
    init {
        test("X of two splits three damage over both targets") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Meteor Shower")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Meteor Shower").single(),
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Player(game.player2Id)),
                xValue = 2,
                damageDistribution = mapOf(bears to 2, game.player2Id to 1)
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
