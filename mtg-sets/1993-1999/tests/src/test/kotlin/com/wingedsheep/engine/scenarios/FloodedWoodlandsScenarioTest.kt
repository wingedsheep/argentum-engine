package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FloodedWoodlandsScenarioTest : ScenarioTestBase() {
    init {
        test("two green attackers require two lands while the red attacker pays nothing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Flooded Woodlands")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Grizzly Bears" to 2, "Llanowar Elves" to 2)).error != null) shouldBe true
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
            if (game.hasPendingDecision()) game.selectCards(listOf(game.findPermanent("Forest")!!)).error shouldBe null
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
