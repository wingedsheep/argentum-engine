package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoblinGrenadiersScenarioTest : ScenarioTestBase() {
    init {
        test("choosing both targets and sacrificing the attacker destroys both") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Goblin Grenadiers")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Island")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Goblin Grenadiers" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null

            val decision = game.getPendingDecision()!!
            game.submitDecision(TargetsResponse(decision.id, mapOf(
                0 to listOf(game.findPermanent("Grizzly Bears")!!),
                1 to listOf(game.findPermanent("Island")!!)
            ))).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Goblin Grenadiers") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
        }
    }
}
