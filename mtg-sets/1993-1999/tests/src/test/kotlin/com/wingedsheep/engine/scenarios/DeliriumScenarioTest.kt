package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DeliriumScenarioTest : ScenarioTestBase() {
    init {
        test("even a tapped attacker deals its power to its controller and no combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Mountain")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withCardInHand(2, "Delirium")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            if (game.state.priorityPlayerId != game.player2Id) game.passPriority()
            game.castSpell(2, "Delirium", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 17
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
