package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class MisfortuneScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent chooses during casting and the second mode affects that player alone") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Misfortune")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.castSpellWithMode(1, "Misfortune", 0).error shouldNotBe null
            game.castSpell(1, "Misfortune").error shouldBe null
            val decision = game.state.pendingDecision as ChooseOptionDecision
            decision.playerId shouldBe game.player2Id
            decision.canCancel shouldBe false
            game.submitDecision(OptionChosenResponse(decision.id, 1)).error shouldBe null
            game.getLifeTotal(2) shouldBe 20
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 20
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 1
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
