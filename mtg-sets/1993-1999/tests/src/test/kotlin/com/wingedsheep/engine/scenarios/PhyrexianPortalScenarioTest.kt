package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhyrexianPortalScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(index: Int = 0, targets: List<ChosenTarget> = emptyList(), x: Int? = null) =
        execute(ActivateAbility(
            player1Id, findPermanent("Phyrexian Portal")!!,
            cardRegistry.getCard("Phyrexian Portal")!!.script.activatedAbilities[index].id,
            targets, xValue = x
        ))

    init {
        test("only the separator sees the cards before the pile choice") {
            val board = scenario().withPlayers().withCardOnBattlefield(1, "Phyrexian Portal")
                .withLandsOnBattlefield(1, "Island", 3)
            repeat(10) { board.withCardInLibrary(1, "Forest") }
            val game = board.build()
            game.activate(targets = listOf(ChosenTarget.Player(game.player2Id))).error shouldBe null
            game.resolveStack()
            val split = game.getPendingDecision() as SelectCardsDecision
            split.playerId shouldBe game.player2Id
            game.selectCards(split.options.take(3)).error shouldBe null
            val pile = game.getPendingDecision() as ChooseOptionDecision
            pile.playerId shouldBe game.player1Id
            pile.optionCardIds.isNullOrEmpty() shouldBe true
            game.submitDecision(OptionChosenResponse(pile.id, 0)).error shouldBe null
            val keep = game.getPendingDecision() as SelectCardsDecision
            keep.options.size shouldBe 7
            game.selectCards(keep.options.take(1)).error shouldBe null
            game.isInHand(1, "Forest") shouldBe true
            game.librarySize(1) shouldBe 6
        }
    }
}
