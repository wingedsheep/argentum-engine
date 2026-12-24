package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.exo.cards.Pandemonium
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pandemonium (EXO #93) — "Whenever a creature enters, that creature's controller may have it deal
 * damage equal to its power to any target of their choice."
 *
 * Pandemonium always sits on the other side from the creature that enters, so the tests can tell the
 * creature's controller (who picks the target and decides) from Pandemonium's.
 */
class PandemoniumScenarioTest : FunSpec({
    val cards = TestCards.all + Pandemonium

    /** Player 1 casts Hill Giant into player 2's Pandemonium and points the trigger at player 2. */
    fun giantAimedAtOpponent(): GameTestDriver = GameTestDriver().apply {
        registerCards(cards)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        putPermanentOnBattlefield(player2, "Pandemonium")
        val giant = putCardInHand(player1, "Hill Giant")
        giveMana(player1, Color.RED, 4)
        castSpell(player1, giant).error shouldBe null
        bothPass().error shouldBe null

        withClue("the creature's controller chooses the target, not Pandemonium's") {
            pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>().playerId shouldBe player1
        }
        submitTargetSelection(player1, listOf(player2)).error shouldBe null
    }

    fun GameTestDriver.decide(yes: Boolean) {
        bothPass().error shouldBe null
        withClue("the creature's controller decides whether it deals damage") {
            pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe player1
        }
        submitYesNo(player1, yes).error shouldBe null
    }

    test("the entering creature's controller has it deal damage equal to its power") {
        val d = giantAimedAtOpponent()
        d.decide(yes = true)
        d.getLifeTotal(d.player2) shouldBe 17
    }

    test("the entering creature's controller may decline") {
        val d = giantAimedAtOpponent()
        d.decide(yes = false)
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("a creature that died in response still deals damage equal to its last-known power") {
        val d = giantAimedAtOpponent()
        val giant = d.findPermanent(d.player1, "Hill Giant")!!
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpellWithTargets(d.player1, bolt, listOf(ChosenTarget.Permanent(giant))).error shouldBe null
        d.bothPass().error shouldBe null
        d.findPermanent(d.player1, "Hill Giant") shouldBe null

        d.decide(yes = true)
        d.getLifeTotal(d.player2) shouldBe 17
    }

    test("a creature that dies before its trigger goes on the stack is still asked for by its controller") {
        val husk = card("Test Husk") {
            manaCost = "{R}"
            typeLine = "Creature — Spirit"
            power = 3
            toughness = 0
        }
        val d = GameTestDriver()
        d.registerCards(cards + husk)
        d.initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(d.player2, "Pandemonium")
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Husk")).error shouldBe null
        d.bothPass().error shouldBe null

        d.findPermanent(d.player1, "Test Husk") shouldBe null
        d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>().playerId shouldBe d.player1
        d.submitTargetSelection(d.player1, listOf(d.player2)).error shouldBe null
        d.decide(yes = true)
        d.getLifeTotal(d.player2) shouldBe 17
    }
})
