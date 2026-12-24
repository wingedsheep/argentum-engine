package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OversimplifyScenarioTest : ScenarioTestBase() {
    init {
        test("each side uses its own creatures' final projected power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Giant Growth")
                .withCardInHand(1, "Oversimplify")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.castSpell(1, "Giant Growth", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Oversimplify").error shouldBe null
            game.resolveStack()
            val fractals = game.findAllPermanents("Fractal Token").associate { game.state.projectedState.getController(it) to game.state.projectedState.getPower(it) }
            fractals[game.player1Id] shouldBe 6
            fractals[game.player2Id] shouldBe 3
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
        }
    }
}
