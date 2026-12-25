package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class TheMasterOfKeysScenarioTest : ScenarioTestBase() {
    init {
        test("the enter trigger uses the chosen X for counters and twice X for mill") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Master of Keys")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .apply { repeat(5) { withCardInLibrary(1, "Island") } }
                .build()
            game.castXSpell(1, "The Master of Keys", 2).error shouldBe null
            game.resolveStack()
            val master = game.findPermanent("The Master of Keys")!!
            game.state.getEntity(master)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.graveyardSize(1) shouldBe 4
        }
    }
}
