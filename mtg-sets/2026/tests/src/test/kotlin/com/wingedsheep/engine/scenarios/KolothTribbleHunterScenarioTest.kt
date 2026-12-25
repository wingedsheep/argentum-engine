package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.mechanics.combat.GoadRules
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KolothTribbleHunterScenarioTest : ScenarioTestBase() {
    init {
        test("each player receives two Tribbles, all goaded by Koloth's controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Koloth, Tribble Hunter")
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            val board = game.state.projectedState
            val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
            tokens.count { board.getController(it) == game.player1Id } shouldBe 2
            tokens.count { board.getController(it) == game.player2Id } shouldBe 2
            val goad = GoadRules(game.state, cardRegistry, services.predicateEvaluator)
            for (token in tokens) {
                ("Tribble" in board.getSubtypes(token)) shouldBe true
                board.getPower(token) shouldBe 2
                board.getToughness(token) shouldBe 1
                board.cantBlock(token) shouldBe true
                goad.goadersOf(token) shouldBe setOf(game.player1Id)
            }
        }
    }
}
