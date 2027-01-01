package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m10.cards.SphinxAmbassador
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sphinx Ambassador (M10 #73) — "Whenever this creature deals combat damage to a player, search that
 * player's library for a card, then that player chooses a card name. If you searched for a creature
 * card that doesn't have that name, you may put it onto the battlefield under your control. Then that
 * player shuffles."
 *
 * Load-bearing claims: the Sphinx's controller searches *before* the damaged player names; the
 * damaged player (not the controller) names the card; a creature card that escapes the name enters
 * under the Sphinx controller's control; a correctly named creature or a noncreature card stays in
 * the library with no offer made.
 */
class SphinxAmbassadorScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(SphinxAmbassador)
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.connect(sphinx: EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(sphinx), player2).error shouldBe null
        var passes = 0
        while (state.pendingDecision == null && passes++ < 20) bothPass()
    }

    fun GameTestDriver.search(card: EntityId) {
        val decision = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the Sphinx's controller searches first, before any name is chosen") {
            decision.playerId shouldBe player1
        }
        decision.options shouldContain card
        submitDecision(player1, CardsSelectedResponse(decision.id, listOf(card))).error shouldBe null
    }

    fun GameTestDriver.name(cardName: String) {
        val decision = state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        withClue("the damaged player names the card") { decision.playerId shouldBe player2 }
        submitDecision(player2, OptionChosenResponse(decision.id, decision.options.indexOf(cardName)))
            .error shouldBe null
    }

    /** Only the searcher knows the card, so the offer is made whether or not it qualifies. */
    fun GameTestDriver.offersNothing() {
        val offer = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        offer.playerId shouldBe player1
        offer.options shouldBe emptyList()
        submitDecision(player1, CardsSelectedResponse(offer.id, emptyList())).error shouldBe null
    }

    test("a creature card that escapes the name may be put onto the battlefield under your control") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Sphinx Ambassador")
        d.removeSummoningSickness(sphinx)
        val giant = d.putCardOnTopOfLibrary(d.player2, "Hill Giant")

        d.connect(sphinx)
        d.getLifeTotal(d.player2) shouldBe 15
        d.search(giant)
        d.name("Grizzly Bears")

        val offer = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        offer.playerId shouldBe d.player1
        offer.options shouldBe listOf(giant)
        offer.minSelections shouldBe 0
        d.submitDecision(d.player1, CardsSelectedResponse(offer.id, listOf(giant))).error shouldBe null

        d.state.getBattlefield() shouldContain giant
        d.getController(giant) shouldBe d.player1
        d.state.getLibrary(d.player2) shouldNotContain giant
    }

    test("declining the offer leaves the creature card in the damaged player's library") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Sphinx Ambassador")
        d.removeSummoningSickness(sphinx)
        val giant = d.putCardOnTopOfLibrary(d.player2, "Hill Giant")

        d.connect(sphinx)
        d.search(giant)
        d.name("Grizzly Bears")

        val offer = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.submitDecision(d.player1, CardsSelectedResponse(offer.id, emptyList())).error shouldBe null

        d.state.getBattlefield() shouldNotContain giant
        d.state.getLibrary(d.player2) shouldContain giant
    }

    test("a correctly named creature card stays in the library and nothing is offered") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Sphinx Ambassador")
        d.removeSummoningSickness(sphinx)
        val giant = d.putCardOnTopOfLibrary(d.player2, "Hill Giant")

        d.connect(sphinx)
        d.search(giant)
        d.name("Hill Giant")

        d.offersNothing()
        d.state.pendingDecision shouldBe null
        d.state.getBattlefield() shouldNotContain giant
        d.state.getLibrary(d.player2) shouldContain giant
    }

    test("a noncreature card can never be put onto the battlefield") {
        val d = driver()
        val sphinx = d.putCreatureOnBattlefield(d.player1, "Sphinx Ambassador")
        d.removeSummoningSickness(sphinx)
        val plains = d.state.getLibrary(d.player2).first()

        d.connect(sphinx)
        d.search(plains)
        d.name("Grizzly Bears")

        d.offersNothing()
        d.state.pendingDecision shouldBe null
        d.state.getBattlefield() shouldNotContain plains
        d.state.getLibrary(d.player2) shouldContain plains
    }
})
