package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JoinTheCollectiveScenarioTest : ScenarioTestBase() {
    init {
        test("only destroyed nonartifact creatures become Borg") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Join the Collective")
                .withLandsOnBattlefield(1, "Plains", 7)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Raging Goblin")
                .withCardOnBattlefield(2, "Optimization Annex")
                .withCardOnBattlefield(1, "Stuffy Doll")
                .build()

            game.castSpell(1, "Join the Collective").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Raging Goblin") shouldBe true
            game.isInGraveyard(2, "Optimization Annex") shouldBe true
            game.isOnBattlefield("Stuffy Doll") shouldBe true
            val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
            tokens.size shouldBe 2
            for (token in tokens) {
                game.state.projectedState.getController(token) shouldBe game.player1Id
                ("Borg" in game.state.projectedState.getSubtypes(token)) shouldBe true
            }
        }
    }
}
