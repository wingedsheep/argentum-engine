package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LatticeLibraryScenarioTest : ScenarioTestBase() {
    init {
        test("Casting the Library itself uses the first X cast of the turn") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Lattice Library")
                .withCardInHand(1, "Ivy Elemental")
                .withLandsOnBattlefield(1, "Forest", 8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Lattice Library", 3).error shouldBe null
            game.resolveStack()
            val library = game.findPermanent("Lattice Library")!!
            game.state.getEntity(library)!!.get<CountersComponent>()!!.getCount(CounterType.STUDY) shouldBe 3
            val fractal = game.findPermanents("Fractal Token").single()
            game.state.projectedState.getPower(fractal) shouldBe 3

            game.castXSpell(1, "Ivy Elemental", 2).error shouldBe null
            game.resolveStack()
            game.findPermanents("Fractal Token") shouldBe listOf(fractal)
        }
    }
}
