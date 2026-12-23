package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class IllusionaryTerrainScenarioTest : ScenarioTestBase() {
    init {
        test("the ordered land type choice replaces basic lands of both players only") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Illusionary Terrain")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Taiga")
                .build()
            game.castSpell(1, "Illusionary Terrain").error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            val option = choice.options.indexOf("Forest → Swamp")
            game.submitDecision(OptionChosenResponse(choice.id, option)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            for (forest in game.findAllPermanents("Forest")) {
                projected.hasSubtype(forest, "Forest") shouldBe false
                projected.hasSubtype(forest, "Swamp") shouldBe true
            }
            projected.hasSubtype(game.findPermanent("Taiga")!!, "Forest") shouldBe true
        }
    }
}
