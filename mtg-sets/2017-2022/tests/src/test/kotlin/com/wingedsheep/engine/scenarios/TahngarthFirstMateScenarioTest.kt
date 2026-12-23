package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TahngarthFirstMateScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent lends the tapped creature to the attack only until combat ends") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Tahngarth, First Mate", tapped = true)
                .build()
            val tahngarth = game.findPermanent("Tahngarth, First Mate")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(tahngarth) shouldBe game.player1Id
            game.state.getEntity(tahngarth)!!.get<AttackingComponent>()!!.defenderId shouldBe game.player2Id
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 13
            game.state.projectedState.getController(tahngarth) shouldBe game.player2Id
        }
    }
}
