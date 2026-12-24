package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.GoadRules
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NettlingNuisanceScenarioTest : ScenarioTestBase() {

    init {
        test("the damaged player receives a Pirate permanently goaded by the Faerie controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nettling Nuisance")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(4) { withCardInLibrary(2, "Plains") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Nettling Nuisance" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            val pirate = game.state.getBattlefield(game.player2Id).single()
            game.state.projectedState.getPower(pirate) shouldBe 4
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.execute(DeclareAttackers(game.player2Id, mapOf(pirate to game.player1Id))).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            val goad = GoadRules(game.state, cardRegistry, PredicateEvaluator(cardRegistry))
            goad.goadersOf(pirate) shouldBe setOf(game.player1Id)
        }
    }
}
