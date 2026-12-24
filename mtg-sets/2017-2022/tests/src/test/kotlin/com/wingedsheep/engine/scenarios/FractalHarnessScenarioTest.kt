package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FractalHarnessScenarioTest : ScenarioTestBase() {
    init {
        test("the Fractal receives X counters and the Harness in one resolution") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fractal Harness")
                .withLandsOnBattlefield(1, "Forest", 5)
                .build()
            val spell = game.findCardsInHand(1, "Fractal Harness").single()
            game.execute(CastSpell(game.player1Id, spell, xValue = 2)).error shouldBe null
            game.resolveStack()
            val fractal = game.findPermanent("Fractal Token")!!
            game.state.projectedState.getPower(fractal) shouldBe 2
            game.state.getEntity(spell)!!.get<AttachedToComponent>()!!.targetId shouldBe fractal
        }
    }
}
