package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MindbenderSporesScenarioTest : ScenarioTestBase() {
    init {
        test("a blocked attacker stays tapped and sheds one fungus counter at its upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Mindbender Spores")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(1, "Plains")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            fun fungus() = game.state.getEntity(bears)!!.get<CountersComponent>()?.getCount(CounterType.FUNGUS)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Mindbender Spores" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            fungus() shouldBe 4
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            fungus() shouldBe 4
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            fungus() shouldBe 3
        }
    }
}
