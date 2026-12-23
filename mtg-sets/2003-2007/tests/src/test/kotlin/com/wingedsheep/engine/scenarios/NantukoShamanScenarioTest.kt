package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.NantukoShaman
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Nantuko Shaman (TSP #208): "When this creature enters, if you control no tapped lands, draw a
 * card. Suspend 1—{2}{G}{G}".
 *
 * The "if" is checked both as the creature enters and as the ability resolves, but not in between.
 */
class NantukoShamanScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(NantukoShaman))
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Casts the Shaman with floating mana and resolves the creature spell, leaving any trigger on the stack. */
    fun GameTestDriver.shamanEnters(me: EntityId) {
        val shaman = putCardInHand(me, "Nantuko Shaman")
        giveMana(me, Color.GREEN, 3)
        castSpell(me, shaman).error shouldBe null
        bothPass()
        findPermanent(me, "Nantuko Shaman") shouldBe shaman
    }

    test("draws a card when you control only untapped lands, whatever the opponent's lands look like") {
        val d = driver()
        val me = d.activePlayer!!
        d.putLandOnBattlefield(me, "Forest")
        d.tapPermanent(d.putLandOnBattlefield(d.getOpponent(me), "Forest"))

        d.shamanEnters(me)
        d.stackSize shouldBe 1
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
    }

    test("does not trigger when lands were tapped to cast it") {
        val d = driver()
        val me = d.activePlayer!!
        repeat(3) { d.putLandOnBattlefield(me, "Forest") }
        val shaman = d.putCardInHand(me, "Nantuko Shaman")

        d.castSpell(me, shaman).error shouldBe null
        d.bothPass()
        d.findPermanent(me, "Nantuko Shaman") shouldBe shaman
        withClue("the condition is false as it enters, so nothing goes on the stack") {
            d.stackSize shouldBe 0
        }
    }

    test("draws nothing when a land is tapped as the ability resolves") {
        val d = driver()
        val me = d.activePlayer!!
        val forest = d.putLandOnBattlefield(me, "Forest")

        d.shamanEnters(me)
        d.stackSize shouldBe 1
        d.tapPermanent(forest)
        val before = d.getHandSize(me)
        d.bothPass()
        d.stackSize shouldBe 0
        d.getHandSize(me) shouldBe before
    }

    test("a land tapped and untapped again before resolution does not stop the draw") {
        val d = driver()
        val me = d.activePlayer!!
        val forest = d.putLandOnBattlefield(me, "Forest")

        d.shamanEnters(me)
        d.tapPermanent(forest)
        d.untapPermanent(forest)
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
    }

    test("suspended, it is cast free with haste next upkeep and draws because your lands have untapped") {
        val d = driver()
        val me = d.activePlayer!!
        repeat(4) { d.putLandOnBattlefield(me, "Forest") }
        val shaman = d.putCardInHand(me, "Nantuko Shaman")

        d.submitSuccess(SuspendCardFromHand(me, shaman))
        d.getExile(me).contains(shaman) shouldBe true
        d.state.getEntity(shaman)?.get<CountersComponent>()?.getCount(CounterType.TIME) shouldBe 1

        d.passPriorityUntil(Step.UPKEEP, me)
        d.bothPass() // remove the last time counter
        d.bothPass() // the cast trigger
        d.submitYesNo(me, true)
        d.bothPass() // the creature spell

        d.findPermanent(me, "Nantuko Shaman") shouldBe shaman
        d.state.projectedState.hasKeyword(shaman, Keyword.HASTE) shouldBe true
        d.stackSize shouldBe 1
        val before = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe before + 1
    }
})
