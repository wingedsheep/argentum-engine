package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MirrorMatchScenarioTest : ScenarioTestBase() {
    init {
        test("the copy enters blocking and leaves at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Island", 6)
                .withCardInHand(2, "Mirror Match")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.state = game.state.copy(priorityPlayerId = game.player2Id)
            game.castSpell(2, "Mirror Match").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Grizzly Bears").size shouldBe 2
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
