package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class NecromanticSelectionScenarioTest : ScenarioTestBase() {
    init {
        test("a destroyed creature from another graveyard returns under the caster as a black Zombie") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Necromantic Selection")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .build()
            game.castSpell(1, "Necromantic Selection").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInGraveyard(2, "Hill Giant")).error shouldBe null
            game.resolveStack()
            val giant = game.findPermanent("Hill Giant")!!
            val projected = game.state.projectedState
            projected.getController(giant) shouldBe game.player1Id
            projected.hasSubtype(giant, "Zombie") shouldBe true
            projected.hasColor(giant, Color.BLACK) shouldBe true
            projected.hasColor(giant, Color.RED) shouldBe true
            game.isInExile(1, "Necromantic Selection") shouldBe true
        }
    }
}
