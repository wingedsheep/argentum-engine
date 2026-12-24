package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SkyhunterStrikeForceScenarioTest : ScenarioTestBase() {

    init {
        test("lieutenant gives another attacker melee while its commander is present") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Skyhunter Strike Force")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val commander = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(commander) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Skyhunter Strike Force")!!) shouldBe 2
        }
    }
}
