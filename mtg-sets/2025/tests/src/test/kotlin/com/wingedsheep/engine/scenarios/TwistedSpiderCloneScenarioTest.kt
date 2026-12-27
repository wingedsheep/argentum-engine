package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class TwistedSpiderCloneScenarioTest : ScenarioTestBase() {
    init {
        test("the entry trigger adds one counter only to your creatures that already have one") {
            val game = scenario()
                .withPlayers("You", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Twisted Spider-Clone")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val counter = CounterType.PLUS_ONE_PLUS_ONE
            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            for (id in listOf(bear, giant)) {
                game.state = game.state.updateEntity(id) { it.with(CountersComponent(mapOf(counter to 2))) }
            }
            game.castSpell(1, "Twisted Spider-Clone").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            fun count(id: EntityId) = game.state.getEntity(id)?.get<CountersComponent>()?.getCount(counter) ?: 0
            count(bear) shouldBe 3
            count(giant) shouldBe 2
            count(game.findPermanent("Twisted Spider-Clone")!!) shouldBe 0
        }
    }
}
