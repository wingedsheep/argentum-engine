package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SingerOfSwiftRiversScenarioTest : ScenarioTestBase() {

    init {
        test("the shield protects a different creature from damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Singer of Swift Rivers")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Shock")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Singer of Swift Rivers").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.get<CountersComponent>()!!.getCount(CounterType.SHIELD) shouldBe 1
            game.castSpell(1, "Shock", bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
