package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class ChromaticArmorScenarioTest : ScenarioTestBase() {
    init {
        test("the last chosen color replaces the first and changing it costs the previous sleight count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Chromatic Armor")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Chromatic Armor", bears).error shouldBe null
            game.resolveStack()
            val first = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(first.id, Color.RED)).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true

            val armor = game.findPermanent("Chromatic Armor")!!
            val ability = cardRegistry.getCard("Chromatic Armor")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, armor, ability.id
            )).error shouldBe null
            game.resolveStack()

            val second = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(second.id, Color.BLUE)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(armor)!!.get<CountersComponent>()!!.getCount(CounterType.SLEIGHT) shouldBe 2
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
