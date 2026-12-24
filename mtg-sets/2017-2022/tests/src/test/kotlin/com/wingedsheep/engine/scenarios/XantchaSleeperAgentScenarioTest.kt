package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class XantchaSleeperAgentScenarioTest : ScenarioTestBase() {
    init {
        test("the owner can activate and draw while the opponent controls Xantcha and loses life") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Xantcha, Sleeper Agent")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInLibrary(1, "Grizzly Bears")
                .build()
            game.castSpell(1, "Xantcha, Sleeper Agent").error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision is ChooseOptionDecision) {
                game.submitDecision(OptionChosenResponse(game.state.pendingDecision!!.id, 0)).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getController(game.findPermanent("Xantcha, Sleeper Agent")!!) shouldBe game.player2Id
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Xantcha, Sleeper Agent")!!,
                cardRegistry.getCard("Xantcha, Sleeper Agent")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
            game.findCardsInHand(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
