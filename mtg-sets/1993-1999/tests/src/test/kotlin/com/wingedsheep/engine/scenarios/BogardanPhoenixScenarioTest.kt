package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class BogardanPhoenixScenarioTest : ScenarioTestBase() {

    init {
        test("returns with a death counter, then uses its last known counters to exile itself") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Bogardan Phoenix")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardsInHand(1, "Lightning Bolt", 2)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Bogardan Phoenix")!!).error shouldBe null
            game.resolveStack()

            val returned = game.findPermanent("Bogardan Phoenix")!!
            game.state.getEntity(returned)?.get<CountersComponent>()?.getCount(CounterType.DEATH) shouldBe 1

            game.castSpell(1, "Lightning Bolt", returned).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Bogardan Phoenix") shouldBe true
        }
    }
}
