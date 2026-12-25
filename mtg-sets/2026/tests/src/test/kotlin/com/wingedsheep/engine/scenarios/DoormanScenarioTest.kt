package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DoormanScenarioTest : ScenarioTestBase() {

    init {
        test("a small blocker is forbidden while a larger non-Wall remains legal") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Doorman")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            val ability = cardRegistry.getCard("Doorman")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Doorman")!!, ability.id, listOf(ChosenTarget.Permanent(wurm))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val denied = game.declareBlockers(mapOf("Grizzly Bears" to listOf("Craw Wurm")))
            (denied.error != null) shouldBe true
            game.declareBlockers(mapOf("Hill Giant" to listOf("Craw Wurm"))).error shouldBe null
        }
    }
}
