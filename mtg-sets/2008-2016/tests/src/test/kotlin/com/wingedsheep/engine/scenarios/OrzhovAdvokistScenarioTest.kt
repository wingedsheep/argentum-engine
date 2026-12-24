package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class OrzhovAdvokistScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent who takes the counters can't attack you until your next turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orzhov Advokist")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
                .withActivePlayer(1).inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.state.activePlayerId shouldBe game.player2Id
            game.getLegalActions(2).none { it.actionType == "DeclareAttackers" && it.validAttackers.orEmpty().isNotEmpty() } shouldBe true
        }

        test("in a three-player game only the one who accepts is held back, and only from you") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all + listOf("Orzhov Advokist").map { cardRegistry.getCard(it)!! })
            val (me, second, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Plains" to 40) })
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            driver.putCreatureOnBattlefield(me, "Orzhov Advokist")
            val taker = driver.putCreatureOnBattlefield(second, "Grizzly Bears")
            val refuser = driver.putCreatureOnBattlefield(third, "Grizzly Bears")
            driver.passPriorityUntil(Step.END, activePlayer = third)
            repeat(20) {
                val decision = driver.pendingDecision
                when {
                    decision is SelectCardsDecision ->
                        driver.submitCardSelection(
                            decision.playerId,
                            if (taker in decision.options) listOf(taker) else decision.options.take(decision.minSelections),
                        )
                    driver.state.activePlayerId == me && driver.state.step == Step.DRAW -> Unit
                    else -> driver.passPriority(driver.state.priorityPlayerId!!)
                }
            }
            driver.state.projectedState.getPower(taker) shouldBe 4

            fun canAttack(player: EntityId, creature: EntityId, defender: EntityId): Boolean {
                driver.passPriorityUntil(Step.DECLARE_ATTACKERS, activePlayer = player)
                return actionProcessor.process(driver.state, DeclareAttackers(player, mapOf(creature to defender)))
                    .result.error == null
            }
            canAttack(second, taker, me) shouldBe false
            canAttack(second, taker, third) shouldBe true
            canAttack(third, refuser, me) shouldBe true
        }
    }
}
