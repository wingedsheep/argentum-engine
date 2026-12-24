package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class SuluHeroicHelmsmanScenarioTest : ScenarioTestBase() {

    init {
        test("a two power pilot adds six charge counters but keeps his printed power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sulu, Heroic Helmsman")
                .withCardOnBattlefield(1, "Starship Enterprise")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ship = game.findPermanent("Starship Enterprise")!!
            val pilot = game.findPermanent("Sulu, Heroic Helmsman")!!
            val station = cardRegistry.getCard("Starship Enterprise")!!.activatedAbilities.single()
            game.execute(ActivateAbility(
                playerId = game.player1Id,
                sourceId = ship,
                abilityId = station.id,
                costPayment = AdditionalCostPayment(tappedPermanents = listOf(pilot))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(ship)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 6
            game.state.projectedState.getPower(pilot) shouldBe 2
        }
    }
}
