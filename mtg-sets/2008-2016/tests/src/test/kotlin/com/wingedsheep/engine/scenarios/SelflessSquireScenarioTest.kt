package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SelflessSquireScenarioTest : ScenarioTestBase() {
    init {
        test("its shield prevents all damage and puts exactly that many counters on the Squire") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Selfless Squire")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Selfless Squire").error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.state.projectedState.getPower(game.findPermanent("Selfless Squire")!!) shouldBe 4
        }

        test("a different shield prevents combat damage after the Squire entered on a prior turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Selfless Squire")
                .withCardInHand(1, "Fog")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Fog").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 20
            game.state.projectedState.getPower(game.findPermanent("Selfless Squire")!!) shouldBe 3
        }
    }
}
