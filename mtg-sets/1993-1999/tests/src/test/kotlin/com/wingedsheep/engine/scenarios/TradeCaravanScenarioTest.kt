package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TradeCaravanScenarioTest : ScenarioTestBase() {
    init {
        test("only an opponent's upkeep allows the two currency payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Trade Caravan")
                .withCardOnBattlefield(1, "Plains", tapped = true)
                .build()
            val caravan = game.findPermanent("Trade Caravan")!!
            val land = game.findPermanent("Plains")!!
            game.state = game.state.updateEntity(caravan) {
                it.with(CountersComponent(mapOf(CounterType.CURRENCY to 2)))
            }
            val ability = cardRegistry.getCard("Trade Caravan")!!.script.activatedAbilities.single()
            val action = ActivateAbility(game.player1Id, caravan, ability.id, listOf(ChosenTarget.Permanent(land)))
            (game.execute(action).error != null) shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.passPriority().error shouldBe null
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
            (game.state.getEntity(caravan)!!.get<CountersComponent>()?.getCount(CounterType.CURRENCY) ?: 0) shouldBe 0
        }
    }
}
