package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ElementalEruptionScenarioTest : ScenarioTestBase() {
    init {
        test("A Dragon Elemental token gets prowess when its controller casts a noncreature spell") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Elemental Eruption")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Elemental Eruption").error shouldBe null
            game.resolveStack()

            val dragon = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Dragon") }
            game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe true
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(dragon) shouldBe 5
            game.state.projectedState.getToughness(dragon) shouldBe 5
        }
    }
}
