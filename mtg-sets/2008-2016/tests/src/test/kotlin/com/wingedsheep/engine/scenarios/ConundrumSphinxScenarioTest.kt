package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m11.cards.ConundrumSphinx
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Conundrum Sphinx (M11 #51) — "Whenever this creature attacks, each player chooses a card name.
 * Then each player reveals the top card of their library. If the card a player revealed has the
 * name they chose, that player puts it into their hand. If it doesn't, that player puts it on the
 * bottom of their library."
 *
 * Load-bearing claims: every player names (active player first) before anything is revealed or
 * moved; each player's card is judged against *their own* name, not another player's; and a
 * match goes to its owner's hand — never the Sphinx controller's — while a miss goes to the bottom
 * of its owner's library.
 */
class ConundrumSphinxScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(ConundrumSphinx)
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Attack with the Sphinx and pass until the trigger asks its first player for a name. */
    fun GameTestDriver.attackWith(sphinx: EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(sphinx), player2).error shouldBe null
        var passes = 0
        while (state.pendingDecision == null && passes++ < 10) bothPass()
    }

    fun GameTestDriver.name(player: EntityId, cardName: String): ExecutionResult {
        val decision = state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        withClue("players name in APNAP order") { decision.playerId shouldBe player }
        return submitDecision(player, OptionChosenResponse(decision.id, decision.options.indexOf(cardName)))
            .also { it.error shouldBe null }
    }

    test("each player's top card is judged against their own name; a miss goes to the bottom") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Conundrum Sphinx")
        d.removeSummoningSickness(sphinx)
        val p1Top = d.putCardOnTopOfLibrary(d.player1, "Grizzly Bears")
        val p2Top = d.putCardOnTopOfLibrary(d.player2, "Hill Giant")

        d.attackWith(sphinx)
        d.name(d.player1, "Grizzly Bears")
        withClue("nothing is revealed or moved until every player has named") {
            d.state.getLibrary(d.player1).first() shouldBe p1Top
            d.getHand(d.player1) shouldNotContain p1Top
        }
        // Player 2 names the card *player 1* revealed — it does not count for player 2's card.
        val result = d.name(d.player2, "Grizzly Bears")

        result.events.filterIsInstance<CardsRevealedEvent>()
            .flatMap { it.cardIds } shouldContainExactlyInAnyOrder listOf(p1Top, p2Top)
        d.getHand(d.player1) shouldContain p1Top
        d.state.getLibrary(d.player2).last() shouldBe p2Top
        d.state.getLibrary(d.player2).first() shouldNotBe p2Top
        d.getHand(d.player2) shouldNotContain p2Top
    }

    test("an opponent's correctly named card goes to that opponent's hand, not the Sphinx controller's") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Conundrum Sphinx")
        d.removeSummoningSickness(sphinx)
        val p1Top = d.putCardOnTopOfLibrary(d.player1, "Grizzly Bears")
        val p2Top = d.putCardOnTopOfLibrary(d.player2, "Hill Giant")

        d.attackWith(sphinx)
        d.name(d.player1, "Hill Giant")
        d.name(d.player2, "Hill Giant")

        d.getHand(d.player2) shouldContain p2Top
        d.getHand(d.player1) shouldNotContain p2Top
        d.state.getLibrary(d.player1).last() shouldBe p1Top
        d.getHand(d.player1) shouldNotContain p1Top
    }
})
