package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OlindaTheObliviousScenarioTest : ScenarioTestBase() {

    init {
        test("an opposing creature receives its first odor counter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Olinda the Oblivious")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Olinda the Oblivious").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hill Giant")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(giant)).error shouldBe null
                game.resolveStack()
            }
            game.state.getEntity(giant)!!.get<CountersComponent>()!!.getCount(CounterType.ODOR) shouldBe 1
        }
    }
}
