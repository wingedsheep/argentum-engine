package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TimeBombScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed Bomb deals its last time counter count to all players and creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Time Bomb")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withLandsOnBattlefield(2, "Plains", 1)
                .build()
            val bomb = game.findPermanent("Time Bomb")!!
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.getEntity(bomb)!!.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 1
            game.execute(ActivateAbility(
                game.player2Id, bomb, cardRegistry.getCard("Time Bomb")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Savannah Lions") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
