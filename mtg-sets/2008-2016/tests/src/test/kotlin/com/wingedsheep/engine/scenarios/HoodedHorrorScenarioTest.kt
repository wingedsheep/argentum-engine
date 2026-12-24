package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class HoodedHorrorScenarioTest : ScenarioTestBase() {
    init {
        test("a tie for most creatures makes Hooded Horror unblockable") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hooded Horror")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val horror = game.findPermanent("Hooded Horror")!!
            game.state.projectedState.hasKeyword(horror, AbilityFlag.CANT_BE_BLOCKED) shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hooded Horror" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.state.projectedState.hasKeyword(horror, AbilityFlag.CANT_BE_BLOCKED) shouldBe true
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hooded Horror"))).error shouldNotBe null
        }

        test("the defending player can block when another player controls more creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hooded Horror")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hooded Horror" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hooded Horror"))).error shouldBe null
        }
    }
}
