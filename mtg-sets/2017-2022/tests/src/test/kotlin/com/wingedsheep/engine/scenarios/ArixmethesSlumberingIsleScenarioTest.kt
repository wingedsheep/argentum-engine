package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class ArixmethesSlumberingIsleScenarioTest : ScenarioTestBase() {
    init {
        test("slumber counters make the tapped Kraken a land until the final counter is gone") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Arixmethes, Slumbering Isle")
                .withCardInHand(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            game.castSpell(1, "Arixmethes, Slumbering Isle").error shouldBe null
            game.resolveStack()
            val isle = game.findPermanent("Arixmethes, Slumbering Isle")!!
            game.state.getEntity(isle)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(isle)!!.get<CountersComponent>()!!.getCount(CounterType.SLUMBER) shouldBe 5
            game.state.projectedState.hasType(isle, "LAND") shouldBe true
            game.state.projectedState.isCreature(isle) shouldBe false
            game.state = game.state.updateEntity(isle) {
                it.with(CountersComponent().withAdded(CounterType.SLUMBER, 1))
            }
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasType(isle, "LAND") shouldBe false
            game.state.projectedState.isCreature(isle) shouldBe true
            game.state.projectedState.getPower(isle) shouldBe 12
        }
    }
}
