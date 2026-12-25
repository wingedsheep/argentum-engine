package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CaptainJanewayEndgameScenarioTest : ScenarioTestBase() {
    init {
        test("two Officers hitting one player together draw one card and create one Officer") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Captain Janeway, Endgame")
                .withCardOnBattlefield(1, "Commander William Riker")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Captain Janeway, Endgame" to 2, "Commander William Riker" to 2)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.handSize(1) shouldBe 1
            val token = game.state.getBattlefield().single { game.state.getEntity(it)?.has<TokenComponent>() == true }
            val board = game.state.projectedState
            ("Officer" in board.getSubtypes(token)) shouldBe true
            board.getPower(token) shouldBe 1
            board.getToughness(token) shouldBe 1
        }
    }
}
