package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class CoralReefScenarioTest : ScenarioTestBase() {
    init {
        test("spend one polyp and tap a newly arrived blue creature for a toughness counter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Coral Reef")
                .withCardOnBattlefield(1, "Sea Sprite", summoningSickness = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            game.castSpell(1, "Coral Reef").error shouldBe null
            game.resolveStack()
            val reef = game.findPermanent("Coral Reef")!!
            val sprite = game.findPermanent("Sea Sprite")!!
            val target = game.findPermanent("Grizzly Bears")!!
            fun polyps() = game.state.getEntity(reef)!!.get<CountersComponent>()!!.getCount(CounterType.POLYP)
            polyps() shouldBe 4
            game.execute(ActivateAbility(
                game.player1Id, reef,
                cardRegistry.getCard("Coral Reef")!!.script.activatedAbilities[1].id,
                targets = listOf(ChosenTarget.Permanent(target)),
                costPayment = AdditionalCostPayment(tappedPermanents = listOf(sprite))
            )).error shouldBe null
            game.state.getEntity(sprite)!!.has<TappedComponent>() shouldBe true
            polyps() shouldBe 3
            game.resolveStack()
            game.state.projectedState.getToughness(target) shouldBe 3
        }
    }
}
