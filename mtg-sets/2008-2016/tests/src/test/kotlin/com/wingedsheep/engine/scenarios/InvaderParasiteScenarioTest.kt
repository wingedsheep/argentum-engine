package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.bfz.cards.OracleOfDust
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Invader Parasite — "Imprint — When this creature enters, exile target land.
 * Whenever a land an opponent controls with the same name as the exiled card enters, this creature
 * deals 2 damage to that player."
 */
class InvaderParasiteScenarioTest : FunSpec({

    val deck = Deck.of("Forest" to 40)

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = deck, skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var steps = 0
        while (state.stack.isNotEmpty() && pendingDecision == null && steps++ < 20) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    /** Casts Invader Parasite for player 1, imprinting [land]. */
    fun GameTestDriver.castParasite(land: EntityId) {
        val inHand = putCardInHand(player1, "Invader Parasite")
        giveMana(player1, Color.RED, 5)
        castSpell(player1, inHand).error shouldBe null
        resolveStack()
        if (pendingDecision is ChooseTargetsDecision) {
            submitTargetSelection(player1, listOf(land)).error shouldBe null
        }
        resolveStack()
        withClue("the imprint isn't optional, so nothing is asked") { pendingDecision shouldBe null }
        state.stack.isEmpty() shouldBe true
    }

    test("an opponent's land with the exiled card's name deals 2 damage to that opponent") {
        val d = driver()
        val forest = d.putLandOnBattlefield(d.player2, "Forest")
        d.putLandOnBattlefield(d.player2, "Mountain")
        d.castParasite(forest)
        d.getExile(d.player2) shouldBe listOf(forest)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.playLand(d.player2, d.findCardInHand(d.player2, "Forest")!!).error shouldBe null
        d.stackSize shouldBe 1
        d.resolveStack()

        d.getLifeTotal(d.player2) shouldBe 18
        d.getLifeTotal(d.player1) shouldBe 20
    }

    test("an opponent's land with another name doesn't trigger") {
        val d = driver()
        val forest = d.putLandOnBattlefield(d.player2, "Forest")
        d.castParasite(forest)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        val island = d.putCardInHand(d.player2, "Island")
        d.playLand(d.player2, island).error shouldBe null

        d.stackSize shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("the imprint is mandatory even on your own land, and your own lands don't trigger it") {
        val d = driver()
        val forest = d.putLandOnBattlefield(d.player1, "Forest")
        d.castParasite(forest)
        d.getExile(d.player1) shouldBe listOf(forest)

        d.playLand(d.player1, d.findCardInHand(d.player1, "Forest")!!).error shouldBe null
        d.stackSize shouldBe 0
        d.getLifeTotal(d.player1) shouldBe 20

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.playLand(d.player2, d.findCardInHand(d.player2, "Forest")!!).error shouldBe null
        d.resolveStack()
        withClue("the exiled card's owner doesn't matter") { d.getLifeTotal(d.player2) shouldBe 18 }
    }

    test("with the exiled card gone from exile, nothing triggers") {
        val d = driver()
        val oracle = d.putCreatureOnBattlefield(d.player1, "Oracle of Dust")
        val forest = d.putLandOnBattlefield(d.player2, "Forest")
        d.castParasite(forest)

        d.giveColorlessMana(d.player1, 2)
        d.submit(
            ActivateAbility(
                playerId = d.player1,
                sourceId = oracle,
                abilityId = OracleOfDust.activatedAbilities.first().id,
                costPayment = AdditionalCostPayment(exiledCards = listOf(forest)),
            )
        ).error shouldBe null
        d.getGraveyard(d.player2) shouldBe listOf(forest)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.playLand(d.player2, d.findCardInHand(d.player2, "Forest")!!).error shouldBe null

        d.stackSize shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("in multiplayer only the entering land's controller is dealt damage") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        val (p1, p2, p3) = d.initMultiplayer(decks = listOf(deck, deck, deck))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val forest = d.putLandOnBattlefield(p2, "Forest")
        d.castParasite(forest)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p3)
        d.playLand(p3, d.findCardInHand(p3, "Forest")!!).error shouldBe null
        d.resolveStack()

        listOf(p1, p2, p3).map { d.getLifeTotal(it) } shouldBe listOf(20, 20, 18)
    }
})
