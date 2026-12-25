package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ConversionApparatusScenarioTest : ScenarioTestBase() {

    init {
        test("the nonmana activation stores energy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Conversion Apparatus")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Conversion Apparatus")!!
            val ability = cardRegistry.getCard("Conversion Apparatus")!!.script.activatedAbilities.first { !it.isManaAbility }
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 3
        }
    }
}
