package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class InvasionPlansScenarioTest : ScenarioTestBase() {
    init {
        test("The attacker assigns mandatory blocks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Invasion Plans")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            CombatDeclarationControl.declarerFor(game.state, game.player2Id) shouldBe game.player1Id
            game.declareBlockers(emptyMap()).error shouldNotBe null
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
        }
    }
}
