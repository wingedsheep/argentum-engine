package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InversionBehemothScenarioTest : ScenarioTestBase() {

    init {
        test("switch two selected creatures at the beginning of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Inversion Behemoth")
                .withCardOnBattlefield(2, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val behemoth = game.findPermanent("Inversion Behemoth")!!
            val thopter = game.findPermanent("Ornithopter")!!
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.selectTargets(listOf(behemoth, thopter)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(behemoth) shouldBe 9
            game.state.projectedState.getToughness(behemoth) shouldBe 2
            game.isInGraveyard(2, "Ornithopter") shouldBe true
        }
    }
}
