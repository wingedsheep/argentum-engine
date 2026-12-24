package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MwonvuliOozeScenarioTest : ScenarioTestBase() {
    init {
        test("both stats track twice the age count plus one") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mwonvuli Ooze")
                .build()
            val ooze = game.findPermanent("Mwonvuli Ooze")!!
            game.state.projectedState.getPower(ooze) shouldBe 1
            game.state = game.state.updateEntity(ooze) { it.with(CountersComponent(mapOf(CounterType.AGE to 3))) }
            game.state.projectedState.getPower(ooze) shouldBe 7
            game.state.projectedState.getToughness(ooze) shouldBe 7
        }
    }
}
