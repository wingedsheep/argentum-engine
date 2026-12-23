package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class JeweledAmuletScenarioTest : ScenarioTestBase() {
    init {
        test("an Amulet charges once and releases exactly the mana type spent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jeweled Amulet")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            val amulet = game.findPermanent("Jeweled Amulet")!!
            val abilities = cardRegistry.getCard("Jeweled Amulet")!!.script.activatedAbilities
            val charge = ActivateAbility(game.player1Id, amulet, abilities[0].id)
            val release = ActivateAbility(game.player1Id, amulet, abilities[1].id)
            (game.execute(release).error != null) shouldBe true
            game.execute(charge).error shouldBe null
            game.resolveStack()
            game.state.getEntity(amulet)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
            game.state = game.state.updateEntity(amulet) { it.without<TappedComponent>() }
            (game.execute(charge).error != null) shouldBe true
            game.execute(release).error shouldBe null
            game.state.stack.size shouldBe 0
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.red shouldBe 1
        }
    }
}
