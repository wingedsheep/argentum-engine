package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RendmawCreakingNestScenarioTest : ScenarioTestBase() {
    init {
        test("both players make tapped Birds and their goad survives the next turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rendmaw, Creaking Nest")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .build()
            game.castSpell(1, "Rendmaw, Creaking Nest").error shouldBe null
            game.resolveStack()
            val birds = game.findPermanents("Bird Token")
            birds.size shouldBe 2
            birds.map { game.state.projectedState.getController(it) }.toSet() shouldBe
                setOf(game.player1Id, game.player2Id)
            val (next, _) = services.turnManager.cleanupPhaseManager.expireGoadedDesignationFor(game.state, game.player1Id)
            for (bird in birds) {
                next.getEntity(bird)!!.has<TappedComponent>() shouldBe true
                next.getEntity(bird)!!.get<GoadedComponent>()!!.goaderIds shouldBe setOf(game.player1Id)
            }
        }

        test("casting a multitype spell makes Birds before it resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rendmaw, Creaking Nest")
                .withCardInHand(1, "Ornithopter")
                .build()
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.state.stack.size shouldBe 2
            game.resolveStack()
            game.findPermanents("Bird Token").size shouldBe 2
        }
    }
}
