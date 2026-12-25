package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WorzelTheProtectorScenarioTest : ScenarioTestBase() {

    init {
        test("zero loyalty ability creates a Cat without changing loyalty") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Worzel, the Protector")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Worzel, the Protector")!!
            val ability = cardRegistry.getCard("Worzel, the Protector")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.findPermanents("Cat Token").size shouldBe 1
            game.state.getEntity(source)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY) shouldBe 4
        }
    }
}
