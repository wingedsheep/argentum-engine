package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HourglassOfTheLostScenarioTest : ScenarioTestBase() {

    init {
        test("adding mana places a time counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hourglass of the Lost")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Hourglass of the Lost")!!
            val ability = cardRegistry.getCard("Hourglass of the Lost")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(source)!!.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 1
        }
    }
}
