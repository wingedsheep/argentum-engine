package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EchoingTruthScenarioTest : ScenarioTestBase() {
    init {
        test("every permanent sharing the target's name goes home, tokens and opponents' included") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Echoing Truth")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears", isToken = true)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpell(1, "Echoing Truth", game.findPermanents("Grizzly Bears").first()).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("a face-down target has no name, so it goes back alone") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Echoing Truth")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val hidden = game.findPermanent("Grizzly Bears")!!
            val other = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(hidden) { it.with(FaceDownComponent) }.updateEntity(other) { it.with(FaceDownComponent) }
            game.castSpell(1, "Echoing Truth", hidden).error shouldBe null
            game.resolveStack()
            (hidden in game.state.getBattlefield()) shouldBe false
            (other in game.state.getBattlefield()) shouldBe true
        }
    }
}
