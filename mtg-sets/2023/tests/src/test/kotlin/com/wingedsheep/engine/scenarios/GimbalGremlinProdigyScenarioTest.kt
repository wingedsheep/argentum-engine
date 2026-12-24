package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GimbalGremlinProdigyScenarioTest : ScenarioTestBase() {

    init {
        test("the new Gremlin counts its own name only once alongside duplicate artifact tokens") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gimbal, Gremlin Prodigy")
                .withCardOnBattlefield(1, "Ornithopter", isToken = true)
                .withCardOnBattlefield(1, "Ornithopter", isToken = true)
                .withCardOnBattlefield(1, "Sol Ring")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val gremlin = game.findPermanent("Gremlin Token")!!
            game.state.projectedState.getPower(gremlin) shouldBe 2
            game.state.projectedState.hasKeyword(gremlin, Keyword.TRAMPLE) shouldBe true
        }
    }
}
