package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MizzixOfTheIzmagnusScenarioTest : ScenarioTestBase() {
    init {
        test("experience is gained only above the threshold and reduces later spells") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mizzix of the Izmagnus")
                .withCardInHand(1, "Divination")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Mountain")
                .build()
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.EXPERIENCE) shouldBe 1
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.EXPERIENCE) shouldBe 2
            game.state.getHand(game.player1Id).size shouldBe 4
        }
    }
}
