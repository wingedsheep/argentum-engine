package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ErrantryScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature can attack only alone") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Errantry")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Errantry", giant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 6
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error != null) shouldBe true
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        }
    }
}
