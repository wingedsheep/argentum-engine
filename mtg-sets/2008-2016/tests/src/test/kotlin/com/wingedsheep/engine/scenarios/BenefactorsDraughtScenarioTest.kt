package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BenefactorsDraughtScenarioTest : ScenarioTestBase() {
    init {
        test("each opposing blocker draws a separate card in addition to the cantrip") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardInHand(1, "Benefactor's Draught")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpell(1, "Benefactor's Draught").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf(
                "Grizzly Bears" to listOf("Hill Giant"),
                "Llanowar Elves" to listOf("Hill Giant"),
            )).error shouldBe null
            game.resolveStack()
            game.state.getHand(game.player1Id).size shouldBe 3
        }
    }
}
