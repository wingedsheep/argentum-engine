package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoblinVandalScenarioTest : ScenarioTestBase() {
    init {
        test("paying red destroys a defending artifact in place of combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Goblin Vandal")
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(2, "Sol Ring")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Goblin Vandal" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null

            game.selectTargets(listOf(game.findPermanent("Sol Ring")!!)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) {
                game.submitManaSourcesAutoPay().error shouldBe null
            }
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            game.isInGraveyard(2, "Sol Ring") shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
