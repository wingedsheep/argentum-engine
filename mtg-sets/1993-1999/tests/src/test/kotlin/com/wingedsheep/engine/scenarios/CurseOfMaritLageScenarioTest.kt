package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CurseOfMaritLageScenarioTest : ScenarioTestBase() {
    init {
        test("both players’ Islands become tapped but Forests are unaffected") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Forest")
                .withCardInHand(1, "Curse of Marit Lage")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.castSpell(1, "Curse of Marit Lage").error shouldBe null
            game.resolveStack()
            for (island in game.findPermanents("Island")) {
                game.state.getEntity(island)!!.has<TappedComponent>() shouldBe true
            }
            game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe false
        }
    }
}
