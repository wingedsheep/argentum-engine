package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CursedScrollScenarioTest : ScenarioTestBase() {
    init {
        test("the named card is compared with the random reveal before dealing damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cursed Scroll")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Cursed Scroll")!!,
                cardRegistry.getCard("Cursed Scroll")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Forest"))).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
