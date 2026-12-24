package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class DismantlingWaveScenarioTest : ScenarioTestBase() {
    init {
        test("an artifact moving to another opponent is no longer a legal target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Dismantling Wave")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Sol Ring")
                .build()
            val thirdPlayer = EntityId.of("player-3")
            game.state = game.state
                .withEntity(thirdPlayer, game.state.getEntity(game.player2Id)!!)
                .copy(turnOrder = game.state.turnOrder + thirdPlayer)
            val ring = game.findPermanent("Sol Ring")!!
            game.castSpell(1, "Dismantling Wave", ring).error shouldBe null
            game.state = game.state.updateEntity(ring) { it.with(ControllerComponent(thirdPlayer)) }
            game.resolveStack()
            game.state.stack.isEmpty() shouldBe true
            game.findPermanent("Sol Ring") shouldBe ring
        }
    }
}
