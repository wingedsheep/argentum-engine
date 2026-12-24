package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NeyaliSunsVanguardScenarioTest : ScenarioTestBase() {

    init {
        test("a token grants double strike and the exiled card remains playable after combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Neyali, Suns' Vanguard")
                .withCardOnBattlefield(1, "Grizzly Bears", isToken = true)
                .withCardInLibrary(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.DOUBLE_STRIKE) shouldBe true
            game.isInExile(1, "Ornithopter") shouldBe true
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpellFromExile(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ornithopter") shouldBe true
        }
    }
}
