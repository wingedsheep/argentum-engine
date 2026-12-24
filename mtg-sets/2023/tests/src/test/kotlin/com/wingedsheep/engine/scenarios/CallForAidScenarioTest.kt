package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CallForAidScenarioTest : ScenarioTestBase() {

    init {
        test("the stolen creature gains haste but cannot attack its old controller") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Call for Aid")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Call for Aid", 2).error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Hill Giant" to 2)).error != null) shouldBe true
        }
    }
}
