package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SevinneTheChronoclasmScenarioTest : ScenarioTestBase() {
    init {
        test("a spell cast from hand does not consume the first graveyard spell trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sevinne, the Chronoclasm")
                .withCardInHand(1, "Dark Ritual")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInGraveyard(1, "Think Twice")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .build()
            game.castSpell(1, "Dark Ritual").error shouldBe null
            game.resolveStack()
            val spell = game.findCardsInGraveyard(1, "Think Twice").single()
            game.execute(CastSpell(
                game.player1Id, spell, useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK,
            )).error shouldBe null
            game.state.stack.size shouldBe 2
            game.resolveStack()
            game.state.getHand(game.player1Id).size shouldBe 2
        }
    }
}
