package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VisionCharmScenarioTest : ScenarioTestBase() {
    init {
        test("the original land type can be nonbasic and the replacement is always basic") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Vision Charm")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Urza's Tower")
                .withCardOnBattlefield(2, "Urza's Mine")
                .build()
            game.castSpellWithMode(1, "Vision Charm", modeIndex = 1).error shouldBe null
            game.resolveStack()
            val original = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(original.id, original.options.indexOf("Urza's"))).error shouldBe null
            val replacement = game.getPendingDecision() as ChooseOptionDecision
            replacement.options.size shouldBe 5
            game.submitDecision(OptionChosenResponse(replacement.id, replacement.options.indexOf("Forest"))).error shouldBe null
            game.resolveStack()
            for (name in listOf("Urza's Tower", "Urza's Mine")) {
                game.state.projectedState.hasSubtype(game.findPermanent(name)!!, "Forest") shouldBe true
            }
        }
    }
}
