package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CrashThePartyScenarioTest : ScenarioTestBase() {

    init {
        test("only tapped creatures you control count and the tokens enter tapped") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Crash the Party")
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .withLandsOnBattlefield(1, "Forest", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Crash the Party").error shouldBe null
            game.resolveStack()

            val rhino = game.findPermanents("Rhino Warrior Token").single()
            game.state.projectedState.getPower(rhino) shouldBe 4
            game.state.getEntity(rhino)?.has<TappedComponent>() shouldBe true
        }
    }
}
