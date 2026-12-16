package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.HeartwoodStoryteller
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Heartwood Storyteller — "Whenever a player casts a noncreature spell, each of that player's
 * opponents may draw a card."
 *
 * The draw goes to the *caster's* opponents, not the Storyteller controller's, and each of them
 * makes the "may" choice — so when the Storyteller's controller casts the spell, it is the
 * opponent who is asked and who draws.
 */
class HeartwoodStorytellerScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(HeartwoodStoryteller))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("its controller casts a noncreature spell: the opponent is asked and may draw") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, "Heartwood Storyteller")

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, targets = listOf(opponent)).error shouldBe null
        d.stackSize shouldBe 2
        val myHand = d.getHandSize(me)
        val opponentHand = d.getHandSize(opponent)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe opponent
        d.submitYesNo(opponent, true)

        d.getHandSize(opponent) shouldBe opponentHand + 1
        d.getHandSize(me) shouldBe myHand
    }

    test("the opponent may decline the draw") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, "Heartwood Storyteller")

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, targets = listOf(opponent)).error shouldBe null
        val myHand = d.getHandSize(me)
        val opponentHand = d.getHandSize(opponent)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe opponent
        d.submitYesNo(opponent, false)

        d.getHandSize(opponent) shouldBe opponentHand
        d.getHandSize(me) shouldBe myHand
    }

    test("an opponent casts a noncreature spell: the Storyteller's controller may draw") {
        val d = driver()
        val caster = d.activePlayer!!
        val owner = d.getOpponent(caster)
        d.putPermanentOnBattlefield(owner, "Heartwood Storyteller")

        val bolt = d.putCardInHand(caster, "Lightning Bolt")
        d.giveMana(caster, Color.RED, 1)
        d.castSpell(caster, bolt, targets = listOf(owner)).error shouldBe null
        d.stackSize shouldBe 2
        val casterHand = d.getHandSize(caster)
        val ownerHand = d.getHandSize(owner)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe owner
        d.submitYesNo(owner, true)

        d.getHandSize(owner) shouldBe ownerHand + 1
        d.getHandSize(caster) shouldBe casterHand
    }

    test("a creature spell doesn't trigger it") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Heartwood Storyteller")

        val bears = d.putCardInHand(me, "Grizzly Bears")
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, bears).error shouldBe null
        d.stackSize shouldBe 1
    }
})
