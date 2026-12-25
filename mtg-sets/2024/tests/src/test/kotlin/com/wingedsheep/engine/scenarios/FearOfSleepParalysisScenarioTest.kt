package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.untapOrConsumeStun
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class FearOfSleepParalysisScenarioTest : ScenarioTestBase() {
    init {
        test("stun counters remain on opposing permanents and are consumed on friendly ones") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fear of Sleep Paralysis")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .withCardOnBattlefield(2, "Island", tapped = true)
                .build()
            val friendly = game.findPermanent("Forest")!!
            val opposing = game.findPermanent("Island")!!
            for (land in listOf(friendly, opposing)) {
                val seeded = game.state.updateEntity(land) { it.with(CountersComponent(mapOf(CounterType.STUN to 1))) }
                val (after, _) = untapOrConsumeStun(seeded, land)
                val permanent = after.getEntity(land)!!
                permanent.has<TappedComponent>() shouldBe true
                permanent.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe (if (land == opposing) 1 else 0)
            }
        }
    }
}
