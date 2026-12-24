package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class KnightOfDawnScenarioTest : ScenarioTestBase() {
    init {
        test("chooses protection on resolution and prevents spells of that color targeting the Knight") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Knight of Dawn")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()
            val knight = game.findPermanent("Knight of Dawn")!!
            game.execute(ActivateAbility(
                game.player1Id, knight, cardRegistry.getCard("Knight of Dawn")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            val color = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(color.id, Color.RED)).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", knight).error shouldNotBe null
        }
    }
}
