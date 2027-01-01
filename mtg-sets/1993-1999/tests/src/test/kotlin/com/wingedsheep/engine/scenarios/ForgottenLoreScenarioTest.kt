package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.support.answerForcedPayments
import com.wingedsheep.mtg.sets.definitions.ice.cards.ForgottenLore
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Forgotten Lore — target opponent chooses a card in your graveyard; pay {G} any number of times to make
 * them choose a different one, then put the last chosen card into your hand.
 */
class ForgottenLoreScenarioTest : FunSpec({

    /** Casts the spell with [extraMana] left over and [names] in the caster's graveyard. */
    class Board(extraMana: Int, vararg names: String) {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + ForgottenLore)
            initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.player1
        val opponent = d.player2
        val cards: List<EntityId> = names.map { d.putCardInGraveyard(me, it) }

        init {
            val spell = d.putCardInHand(me, "Forgotten Lore")
            d.giveMana(me, Color.GREEN, 1 + extraMana)
            d.castSpell(me, spell, targets = listOf(opponent))
            d.bothPass()
        }

        /** The opponent is offered exactly [offered] and chooses [pick]. */
        fun choose(pick: EntityId, offered: List<EntityId>) {
            val decision = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe opponent
            decision.options shouldContainExactlyInAnyOrder offered
            d.submitCardSelection(opponent, listOf(pick))
        }

        /** The caster is asked to pay, about [subject], and answers [yes]. */
        fun pay(subject: EntityId?, yes: Boolean) {
            val decision = d.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            decision.playerId shouldBe me
            decision.context.subjectEntityId shouldBe subject
            d.submitYesNo(me, yes)
        }

        fun returned(): List<EntityId> = d.getHand(me).filter { it in cards }
    }

    test("without paying, the opponent's one choice goes to hand") {
        val b = Board(1, "Grizzly Bears", "Lightning Bolt")
        val (bears, bolt) = b.cards
        b.choose(bears, offered = listOf(bears, bolt))
        b.pay(subject = bears, yes = false)

        b.d.state.pendingDecision shouldBe null
        b.returned() shouldBe listOf(bears)
        withClue("the other card and the spell stay in the graveyard") {
            b.d.getGraveyardCardNames(b.me) shouldContainExactlyInAnyOrder listOf("Lightning Bolt", "Forgotten Lore")
        }
    }

    test("each payment makes them choose a card not chosen before, and only the last one returns") {
        val b = Board(3, "Grizzly Bears", "Lightning Bolt", "Giant Growth", "Centaur Courser")
        val (bears, bolt, growth, courser) = b.cards
        b.choose(bears, offered = listOf(bears, bolt, growth, courser))
        b.pay(subject = bears, yes = true)
        b.choose(bolt, offered = listOf(bolt, growth, courser))
        b.pay(subject = bolt, yes = true)
        b.choose(growth, offered = listOf(growth, courser))
        b.pay(subject = growth, yes = false)

        b.returned() shouldBe listOf(growth)
        b.d.state.pendingDecision shouldBe null
    }

    test("the payment is still offered once every card was chosen, and the last chosen card returns") {
        val b = Board(3, "Grizzly Bears", "Lightning Bolt")
        val (bears, bolt) = b.cards
        b.choose(bears, offered = listOf(bears, bolt))
        b.pay(subject = bears, yes = true)
        // Only Lightning Bolt is left, so the opponent's choice makes itself.
        b.pay(subject = bolt, yes = true)
        // Nothing is left to choose: this pass skips the choice but asks about {G} again.
        b.pay(subject = null, yes = true)

        withClue("the third payment used up the mana, so the next question can only be refused") {
            b.d.answerForcedPayments()
            b.d.state.pendingDecision shouldBe null
        }
        b.returned() shouldBe listOf(bolt)
    }

    test("with no mana to pay, the first choice is final") {
        val b = Board(0, "Grizzly Bears", "Lightning Bolt")
        val (bears, bolt) = b.cards
        b.choose(bolt, offered = listOf(bears, bolt))
        b.d.answerForcedPayments()

        b.d.state.pendingDecision shouldBe null
        b.returned() shouldBe listOf(bolt)
    }

    test("an empty graveyard returns nothing") {
        val b = Board(0)
        b.d.answerForcedPayments()

        b.d.state.pendingDecision shouldBe null
        b.returned().shouldBeEmpty()
        b.d.getGraveyardCardNames(b.me) shouldBe listOf("Forgotten Lore")
    }
})
