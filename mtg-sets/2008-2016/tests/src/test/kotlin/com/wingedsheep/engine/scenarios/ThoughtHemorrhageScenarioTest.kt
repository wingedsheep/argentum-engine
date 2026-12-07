package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.ThoughtHemorrhage
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Thought Hemorrhage (ARB #47) — "Choose a nonland card name. Target player reveals their hand.
 * Thought Hemorrhage deals 3 damage to that player for each card with the chosen name revealed this
 * way. Search that player's graveyard, hand, and library for all cards with that name and exile
 * them. Then that player shuffles."
 *
 * The damage counts only the named cards in hand; graveyard copies must all be exiled, while hand
 * and library copies are a hidden-zone search the caster may fail to find (2009-05-01 ruling).
 */
class ThoughtHemorrhageScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ThoughtHemorrhage)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castAt(target: EntityId): ChooseOptionDecision {
        giveMana(player1, Color.BLACK, 3)
        giveMana(player1, Color.RED, 1)
        val spell = putCardInHand(player1, "Thought Hemorrhage")
        val cast = castSpellWithTargets(player1, spell, listOf(ChosenTarget.Player(target)))
        withClue(cast.error ?: "casting Thought Hemorrhage failed") { cast.outcome shouldBe Outcome.Done }
        bothPass()
        return pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
    }

    test("deals 3 damage per named card in hand and exiles every graveyard copy plus the found ones") {
        val d = driver()
        val inGraveyard = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inHandA = d.putCardInHand(d.player2, "Centaur Courser")
        val inHandB = d.putCardInHand(d.player2, "Centaur Courser")
        val inLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")
        val otherHand = d.putCardInHand(d.player2, "Savannah Lions")
        val life = d.getLifeTotal(d.player2)

        val naming = d.castAt(d.player2)
        withClue("land names are not offered") { naming.options shouldNotContain "Swamp" }
        d.submitDecision(d.player1, OptionChosenResponse(naming.id, naming.options.indexOf("Centaur Courser")))

        withClue("two named cards were revealed in hand: 6 damage, the graveyard copy doesn't count") {
            d.getLifeTotal(d.player2) shouldBe life - 6
        }

        val select = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("only the hidden-zone copies are optional; the graveyard copy must be found") {
            select.playerId shouldBe d.player1
            select.options shouldContainExactlyInAnyOrder listOf(inHandA, inHandB, inLibrary)
        }
        d.submitCardSelection(d.player1, listOf(inHandA, inLibrary))

        val exile = d.getExile(d.player2)
        listOf(inGraveyard, inHandA, inLibrary).forEach { exile shouldContain it }
        d.getHand(d.player2) shouldContain inHandB
        d.getHand(d.player2) shouldContain otherHand
        d.getGraveyardCardNames(d.player1) shouldContain "Thought Hemorrhage"
    }

    test("no named card in hand deals no damage, but the graveyard copies are still exiled") {
        val d = driver()
        val inGraveyardA = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inGraveyardB = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")
        d.putCardInHand(d.player2, "Savannah Lions")
        val life = d.getLifeTotal(d.player2)

        val naming = d.castAt(d.player2)
        d.submitDecision(d.player1, OptionChosenResponse(naming.id, naming.options.indexOf("Centaur Courser")))
        d.submitCardSelection(d.player1, listOf(inLibrary))

        d.getLifeTotal(d.player2) shouldBe life
        d.getExile(d.player2) shouldContainExactlyInAnyOrder listOf(inGraveyardA, inGraveyardB, inLibrary)
    }
})
