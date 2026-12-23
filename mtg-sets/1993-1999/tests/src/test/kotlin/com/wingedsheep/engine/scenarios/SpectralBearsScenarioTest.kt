package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpectralBearsScenarioTest : ScenarioTestBase() {
    init {
        for (token in listOf(false, true)) {
            test("only a nontoken black permanent allows normal untapping (token = $token)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Spectral Bears")
                    .withCardOnBattlefield(2, "Drudge Skeletons", isToken = token)
                    .withCardInLibrary(2, "Swamp")
                    .build()
                val bears = game.findPermanent("Spectral Bears")!!
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Spectral Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe token
            }
        }
    }
}
