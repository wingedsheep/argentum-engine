package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class ChokingVinesScenarioTest : ScenarioTestBase() {
    init {
        test("an attacker with no blocker deals no combat damage after becoming blocked") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Choking Vines")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Choking Vines", 1, bears).error shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.castXSpell(1, "Choking Vines", 1, bears).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
