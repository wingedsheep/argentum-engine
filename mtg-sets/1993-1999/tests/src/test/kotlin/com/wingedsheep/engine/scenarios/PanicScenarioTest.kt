package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PanicScenarioTest : ScenarioTestBase() {
    init {
        test("Panic can only be cast in early combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Panic")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            (game.castSpell(1, "Panic", bears).error != null) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpell(1, "Panic", bears).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error != null) shouldBe true
        }
    }
}
