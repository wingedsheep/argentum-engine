package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DesperateGambitScenarioTest : ScenarioTestBase() {
    init {
        test("the chosen source doubles or prevents exactly one damage event") {
            val outcomes = mutableSetOf<Int>()
            for (seed in 1L..16L) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Prodigal Sorcerer")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardInHand(1, "Desperate Gambit")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withRngSeed(seed)
                    .build()
                val source = game.findPermanent("Prodigal Sorcerer")!!
                game.castSpell(1, "Desperate Gambit").error shouldBe null
                game.resolveStack()
                when (val choice = game.getPendingDecision()) {
                    is SelectCardsDecision -> {
                        choice.options.contains(game.findPermanent("Hill Giant")!!) shouldBe false
                        game.selectCards(listOf(source)).error shouldBe null
                    }
                    is ChooseOptionDecision -> {
                        choice.options.contains("Hill Giant") shouldBe false
                        val selected = choice.options.indexOf("Prodigal Sorcerer")
                        game.submitDecision(OptionChosenResponse(choice.id, selected)).error shouldBe null
                    }
                    else -> error("Expected a damage source choice, got $choice")
                }
                game.resolveStack()
                val shot = ActivateAbility(
                    game.player1Id, source, cardRegistry.getCard("Prodigal Sorcerer")!!.activatedAbilities.single().id,
                    listOf(ChosenTarget.Player(game.player2Id))
                )
                game.execute(shot).error shouldBe null
                game.resolveStack()
                val afterFirst = game.getLifeTotal(2)
                outcomes += afterFirst
                game.state = game.state.updateEntity(source) { it.without<TappedComponent>() }
                game.execute(shot).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe afterFirst - 1
                if (outcomes.size == 2) break
            }
            outcomes shouldBe setOf(18, 20)
        }
    }
}
