package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class UndergrowthScenarioTest : ScenarioTestBase() {
    init {
        for (paid in listOf(false, true)) {
            test("red combat damage is exempt only when paid = $paid") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Undergrowth")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withCardOnBattlefield(1, "Mountain")
                    .build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
                game.execute(CastSpell(
                    game.player1Id, game.state.getHand(game.player1Id).single(),
                    declaredCostSlot = if (paid) ChoiceSlot.ADDITIONAL_COST_PAID else null
                )).error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.getLifeTotal(2) shouldBe if (paid) 17 else 20
            }
        }
    }
}
