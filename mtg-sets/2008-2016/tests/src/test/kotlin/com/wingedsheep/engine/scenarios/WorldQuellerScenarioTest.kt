package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * World Queller — {3}{W}{W} Creature — Avatar 4/4 (ZEN #39).
 *
 * "At the beginning of your upkeep, you may choose a card type. If you do, each player sacrifices
 * a permanent of their choice of that type."
 *
 * Pins that the edict reads the type chosen on resolution — for the first chooser and, across the
 * sacrifice continuation, for the next player too — and that declining sacrifices nothing.
 */
class WorldQuellerScenarioTest : ScenarioTestBase() {

    private fun toQuellerUpkeep(): TestGame {
        val game = scenario()
            .withPlayers("Queller", "Opponent")
            .withCardOnBattlefield(1, "World Queller")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Plains", 2)
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLandsOnBattlefield(2, "Mountain", 2)
            .withCardInLibrary(1, "Plains")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(2)
            .withPriorityPlayer(2)
            .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            .build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.resolveStack()
        return game
    }

    private fun TestGame.chooseType(type: String) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(type))).error shouldBe null
    }

    private fun TestGame.sacrifice(playerName: String, cardName: String) {
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        val player = if (playerName == "Queller") player1Id else player2Id
        decision.playerId shouldBe player
        val choice = findPermanents(cardName).single { state.projectedState.getController(it) == player }
        withClue("only creatures are offered") { decision.options.size shouldBe 2 }
        selectCards(listOf(choice)).error shouldBe null
    }

    init {
        test("choosing creature makes each player sacrifice a creature of their choice") {
            val game = toQuellerUpkeep()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.chooseType("Creature")

            game.sacrifice("Queller", "Grizzly Bears")
            game.sacrifice("Opponent", "Hill Giant")
            game.resolveStack()

            game.isOnBattlefield("World Queller") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe false
            withClue("only the opponent's Bears survive") { game.findPermanents("Grizzly Bears").size shouldBe 1 }
            game.state.projectedState.getController(game.findPermanents("Grizzly Bears").single()) shouldBe game.player2Id
            withClue("lands are untouched") {
                game.findPermanents("Plains").size shouldBe 2
                game.findPermanents("Mountain").size shouldBe 2
            }
        }

        test("choosing land makes each player sacrifice a land, not a creature") {
            val game = toQuellerUpkeep()
            game.answerYesNo(true).error shouldBe null
            game.chooseType("Land")

            for (land in listOf("Plains", "Mountain")) {
                val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                withClue("only $land lands are offered") {
                    decision.options.toSet() shouldBe game.findPermanents(land).toSet()
                }
                game.selectCards(listOf(decision.options.first())).error shouldBe null
            }
            game.resolveStack()

            game.findPermanents("Plains").size shouldBe 1
            game.findPermanents("Mountain").size shouldBe 1
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.findPermanents("Grizzly Bears").size shouldBe 2
        }

        test("declining the choice sacrifices nothing") {
            val game = toQuellerUpkeep()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe true
            game.findPermanents("Grizzly Bears").size shouldBe 2
            game.findPermanents("Plains").size shouldBe 2
        }
    }
}
