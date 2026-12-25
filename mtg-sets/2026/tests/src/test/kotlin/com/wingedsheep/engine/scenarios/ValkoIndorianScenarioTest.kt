package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ValkoIndorianScenarioTest : ScenarioTestBase() {

    init {
        test("only Phyrexians gain both keywords") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Valko Indorian")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Glistener Elf")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val elf = game.findPermanent("Glistener Elf")!!
            projected.hasKeyword(elf, Keyword.MENACE) shouldBe true
            projected.hasKeyword(elf, Keyword.LIFELINK) shouldBe true
            projected.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.MENACE) shouldBe false
        }
    }
}
