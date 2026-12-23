package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ReflectDamageScenarioTest : ScenarioTestBase() {
    init {
        test("redirects a chosen source's next combat damage to its controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(1, "Plains")
                .withCardInHand(1, "Reflect Damage")
                .build()
            game.castSpell(1, "Reflect Damage").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
