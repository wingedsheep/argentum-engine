package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Wild Evocation {5}{R} — Enchantment (M11 #160).
 * "At the beginning of each player's upkeep, that player reveals a card at random from their hand.
 *  If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it
 *  without paying its mana cost if able."
 *
 * Pins: the trigger acts for the *upkeep player*, not Wild Evocation's controller (their hand, their
 * battlefield, their cast and target choice); the cast is mandatory (no yes/no) and ignores
 * sorcery-speed timing; a spell with no legal target stays in hand; an empty hand does nothing.
 * The upkeep player's hand is set to a single card so the random pick is deterministic.
 */
class WildEvocationScenarioTest : FunSpec({

    /** Player 1 controls Wild Evocation; the opponent's hand holds exactly [handCards]. */
    fun setup(vararg handCards: String): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(d.player1, "Wild Evocation")
        val opponent = d.player2
        d.getHand(opponent).toList().forEach { d.moveToGraveyard(it) }
        handCards.forEach { d.putCardInHand(opponent, it) }
        return d to opponent
    }

    fun GameTestDriver.toOpponentsUpkeep(opponent: EntityId) {
        passPriorityUntil(Step.UPKEEP, opponent)
        currentStep shouldBe Step.UPKEEP
        withClue("Wild Evocation's trigger is waiting on the stack") { stackSize shouldBe 1 }
    }

    test("a creature revealed from hand is cast for free by the upkeep player") {
        val (d, opponent) = setup("Centaur Courser")

        d.toOpponentsUpkeep(opponent)
        d.bothPass() // resolve the trigger: reveal Courser, then cast it (no may prompt)
        withClue("the cast is not optional") { (d.state.pendingDecision is YesNoDecision) shouldBe false }
        withClue("the creature spell is on the stack during upkeep") { d.stackSize shouldBe 1 }

        d.bothPass() // resolve Courser
        withClue("the upkeep player cast it, so they control it") {
            d.findPermanent(opponent, "Centaur Courser") shouldNotBe null
        }
        d.findPermanent(d.player1, "Centaur Courser") shouldBe null
        d.findCardInHand(opponent, "Centaur Courser") shouldBe null
    }

    test("a land revealed from hand is put onto the battlefield under the upkeep player's control") {
        val (d, opponent) = setup("Forest")

        d.toOpponentsUpkeep(opponent)
        d.bothPass()

        d.findPermanent(opponent, "Forest") shouldNotBe null
        d.findPermanent(d.player1, "Forest") shouldBe null
        d.findCardInHand(opponent, "Forest") shouldBe null
        d.stackSize shouldBe 0
    }

    test("the upkeep player chooses the free spell's targets") {
        val (d, opponent) = setup("Lightning Bolt")

        d.toOpponentsUpkeep(opponent)
        d.bothPass()

        val decision = d.state.pendingDecision
        decision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.playerId shouldBe opponent
        d.submitTargetSelection(opponent, listOf(d.player1)).error shouldBe null
        d.bothPass()

        d.getLifeTotal(d.player1) shouldBe 17
    }

    test("a spell with no legal target can't be cast and stays in hand") {
        // No creature is on the battlefield, so Giant Growth has nothing to target.
        val (d, opponent) = setup("Giant Growth")

        d.toOpponentsUpkeep(opponent)
        d.bothPass()

        d.stackSize shouldBe 0
        d.state.pendingDecision shouldBe null
        d.findCardInHand(opponent, "Giant Growth") shouldNotBe null
    }

    test("an empty hand reveals nothing") {
        val (d, opponent) = setup()

        d.toOpponentsUpkeep(opponent)
        d.bothPass()

        d.stackSize shouldBe 0
        d.state.pendingDecision shouldBe null
        d.getHandSize(opponent) shouldBe 0
    }
})
