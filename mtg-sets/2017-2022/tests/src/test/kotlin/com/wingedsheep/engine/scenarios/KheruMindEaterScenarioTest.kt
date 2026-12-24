package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KheruMindEaterScenarioTest : ScenarioTestBase() {
    init {
        test("a face-down card chosen by the damaged player leaves their hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kheru Mind-Eater")
                .withCardInHand(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Kheru Mind-Eater" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            game.handSize(2) shouldBe 0
        }
    }
}
