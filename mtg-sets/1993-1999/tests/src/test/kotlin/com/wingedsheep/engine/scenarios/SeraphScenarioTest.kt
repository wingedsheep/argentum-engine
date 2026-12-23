package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SeraphScenarioTest : ScenarioTestBase() {
    init {
        test("a killed blocker returns for the attacker then dies when Seraph leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Seraph")
                .withCardOnBattlefield(2, "Scryb Sprites")
                .withCardInHand(1, "Swords to Plowshares")
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Seraph" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Scryb Sprites" to listOf("Seraph"))).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val sprites = game.findPermanent("Scryb Sprites")!!
            game.state.projectedState.getController(sprites) shouldBe game.player1Id
            game.castSpell(1, "Swords to Plowshares", game.findPermanent("Seraph")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Scryb Sprites") shouldBe true
        }
    }
}
