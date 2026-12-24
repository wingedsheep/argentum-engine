package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class RayamiFirstOfTheFallenScenarioTest : ScenarioTestBase() {
    init {
        test("an opposing creature exiled on death shares its keywords through the blood counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rayami, First of the Fallen")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val flyer = game.findPermanent("Ornithopter")!!
            val rayami = game.findPermanent("Rayami, First of the Fallen")!!
            game.state.projectedState.hasKeyword(rayami, Keyword.FLYING) shouldBe false
            game.castSpell(1, "Lightning Bolt", flyer).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Ornithopter") shouldBe true
            game.state.getEntity(flyer)!!.get<CountersComponent>()!!.getCount(CounterType.BLOOD) shouldBe 1
            game.state.projectedState.hasKeyword(rayami, Keyword.FLYING) shouldBe true
            game.state = game.state.updateEntity(flyer) { it.without<CountersComponent>() }
            game.state.projectedState.hasKeyword(rayami, Keyword.FLYING) shouldBe false
        }
    }
}
