package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.NightshadeAssassin
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Nightshade Assassin (TSP #121): "When this creature enters, you may reveal X black cards in your
 * hand. If you do, target creature gets -X/-X until end of turn. Madness {1}{B}"
 *
 * The target is locked in on the stack; X is chosen, and the cards revealed, only on resolution.
 */
class NightshadeAssassinScenarioTest : FunSpec({

    val opponentDiscard = card("Opponent Discard") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        oracleText = "Each opponent discards a card."
        spell { effect = Effects.EachOpponentDiscards(1) }
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(NightshadeAssassin, opponentDiscard))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, me, driver.getOpponent(me))
    }

    /** Resolve the Assassin spell, leaving its enters trigger waiting for a target or on the stack. */
    fun GameTestDriver.enterAssassin(me: EntityId): EntityId {
        val assassin = putCardInHand(me, "Nightshade Assassin")
        giveMana(me, Color.BLACK, 4)
        castSpell(me, assassin).error shouldBe null
        bothPass()
        return assassin
    }

    fun GameTestDriver.stats(creature: EntityId): Pair<Int?, Int?> =
        state.projectedState.getPower(creature) to state.projectedState.getToughness(creature)

    test("the target gets -X/-X for the black cards revealed, which stay in hand") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        val black = listOf("Black Creature", "Black Creature", "Doom Blade").map { driver.putCardInHand(me, it) }
        driver.putCardInHand(me, "Lightning Bolt")

        driver.enterAssassin(me)
        driver.submitTargetSelection(me, listOf(courser)).error shouldBe null
        withClue("nothing is revealed while the ability is still on the stack") {
            driver.events.none { it is CardsRevealedEvent } shouldBe true
        }
        driver.bothPass()

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("only black cards may be revealed; Swamps and the Bolt are not black") {
            decision.playerId shouldBe me
            decision.options.toSet() shouldBe black.toSet()
        }
        val chosen = black.take(2)
        driver.submitCardSelection(me, chosen).error shouldBe null

        driver.stats(courser) shouldBe (1 to 1)
        driver.getHand(me) shouldContainAll black
        withClue("only the chosen cards are shown to the opponent") {
            val reveal = driver.events.filterIsInstance<CardsRevealedEvent>().single()
            reveal.revealingPlayerId shouldBe me
            reveal.cardIds.toSet() shouldBe chosen.toSet()
        }
    }

    test("revealing nothing leaves the target unchanged") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.putCardInHand(me, "Doom Blade")

        driver.enterAssassin(me)
        driver.submitTargetSelection(me, listOf(courser)).error shouldBe null
        driver.bothPass()
        driver.submitCardSelection(me, emptyList()).error shouldBe null

        driver.stats(courser) shouldBe (3 to 3)
        driver.events.none { it is CardsRevealedEvent } shouldBe true
    }

    test("alone on the battlefield it must target itself, and survives when no black card can be revealed") {
        val (driver, me, _) = setup()
        val assassin = driver.enterAssassin(me)
        if (driver.pendingDecision is ChooseTargetsDecision) {
            driver.submitTargetSelection(me, listOf(assassin)).error shouldBe null
        }
        withClue("the trigger is on the stack, targeting the Assassin") {
            driver.state.stack.size shouldBe 1
        }
        driver.bothPass()

        withClue("asked even with nothing to reveal, so the opponent can't infer the hand holds no black card") {
            driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldBe emptyList()
        }
        driver.submitCardSelection(me, emptyList()).error shouldBe null
        driver.state.stack.size shouldBe 0
        driver.stats(assassin) shouldBe (2 to 1)
    }

    test("if the target is gone on resolution, no cards are revealed") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.putCardInHand(me, "Doom Blade")
        val bolt = driver.putCardInHand(me, "Lightning Bolt")

        driver.enterAssassin(me)
        driver.submitTargetSelection(me, listOf(courser)).error shouldBe null
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(courser)).error shouldBe null
        driver.bothPass()
        driver.getGraveyard(opponent) shouldContain courser

        driver.bothPass()
        driver.pendingDecision shouldBe null
        driver.state.stack.size shouldBe 0
        driver.events.none { it is CardsRevealedEvent } shouldBe true
    }

    test("cast for madness on an opponent's turn, it shrinks a creature right away") {
        val (driver, active, owner) = setup()
        val courser = driver.putCreatureOnBattlefield(active, "Centaur Courser")
        driver.getHand(owner).forEach { driver.moveToGraveyard(it) }
        val assassin = driver.putCardInHand(owner, "Nightshade Assassin")
        val black = List(3) { driver.putCardInHand(owner, "Black Creature") }

        val discard = driver.putCardInHand(active, "Opponent Discard")
        driver.giveMana(active, Color.BLACK, 1)
        driver.castSpell(active, discard).error shouldBe null
        driver.bothPass()
        driver.submitCardSelection(owner, listOf(assassin)).error shouldBe null
        driver.getExile(owner) shouldContain assassin

        driver.giveMana(owner, Color.BLACK, 2)
        driver.bothPass()
        driver.submitYesNo(owner, true).error shouldBe null
        driver.bothPass()
        driver.getCreatures(owner) shouldBe listOf(assassin)

        driver.submitTargetSelection(owner, listOf(courser)).error shouldBe null
        driver.bothPass()
        driver.submitCardSelection(owner, black).error shouldBe null
        driver.getGraveyard(active) shouldContain courser
    }
})
