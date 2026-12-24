package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class XiraTheGoldenStingScenarioTest : ScenarioTestBase() {

    init {
        test("an egg on the dying creature draws a card and creates a flying Insect") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Xira, the Golden Sting")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Xira, the Golden Sting" to 2)).error shouldBe null

            val bear = game.findPermanent("Grizzly Bears")!!
            if (game.state.pendingDecision != null) game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bear)!!.get<CountersComponent>()!!.getCount(CounterType.EGG) shouldBe 1
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            val insect = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Insect") }
            game.state.projectedState.hasKeyword(insect, "FLYING") shouldBe true
        }
    }
}
