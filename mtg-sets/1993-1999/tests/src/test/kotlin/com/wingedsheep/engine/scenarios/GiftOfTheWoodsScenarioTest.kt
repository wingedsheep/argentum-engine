package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GiftOfTheWoodsScenarioTest : ScenarioTestBase() {
    init {
        for (host in listOf("Grizzly Bears", "Hill Giant")) {
            test("only the enchanted combatant gets the bonus when $host is enchanted") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardAttachedTo(1, "Gift of the Woods", host)
                    .build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(1) shouldBe 21
                game.state.projectedState.getToughness(game.findPermanent("Grizzly Bears")!!) shouldBe
                    if (host == "Grizzly Bears") 5 else 2
                game.state.projectedState.getToughness(game.findPermanent("Hill Giant")!!) shouldBe
                    if (host == "Hill Giant") 6 else 3
            }
        }
    }
}
