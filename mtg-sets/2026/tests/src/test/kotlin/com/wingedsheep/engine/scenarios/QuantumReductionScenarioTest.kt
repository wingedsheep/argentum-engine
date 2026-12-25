package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class QuantumReductionScenarioTest : ScenarioTestBase() {

    init {
        test("only teamwork lets the Aura be cast during combat") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Quantum Reduction")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Shivan Dragon")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            val dragon = game.findPermanent("Shivan Dragon")!!
            (game.castSpell(1, "Quantum Reduction", dragon).error != null) shouldBe true
            game.castSpellWithTeamwork(1, "Quantum Reduction", "Grizzly Bears", targetId = dragon).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(dragon) shouldBe 0
            game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe false
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
