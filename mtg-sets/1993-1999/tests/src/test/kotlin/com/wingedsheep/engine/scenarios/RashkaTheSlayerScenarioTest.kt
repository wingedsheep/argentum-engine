package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RashkaTheSlayerScenarioTest : ScenarioTestBase() {
    init {
        test("blocking two black attackers triggers only once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Scathe Zombies")
                .withCardOnBattlefield(1, "Drudge Skeletons")
                .withCardOnBattlefield(2, "Rashka the Slayer")
                .withCardAttachedTo(2, "Vanguard's Shield", "Rashka the Slayer")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            val rashka = game.findPermanent("Rashka the Slayer")!!
            val attackers = listOf("Scathe Zombies", "Drudge Skeletons")
            game.declareAttackers(attackers.associateWith { 2 }).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Rashka the Slayer" to attackers)).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.state.projectedState.getPower(rashka) shouldBe 4
            game.state.projectedState.getToughness(rashka) shouldBe 8
        }

        test("being blocked by a black creature does not trigger Rashka") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rashka the Slayer")
                .withCardOnBattlefield(2, "Scathe Zombies")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()
            game.declareAttackers(mapOf("Rashka the Slayer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Scathe Zombies" to listOf("Rashka the Slayer"))).error shouldBe null
            game.state.stack.size shouldBe 0
        }
    }
}
