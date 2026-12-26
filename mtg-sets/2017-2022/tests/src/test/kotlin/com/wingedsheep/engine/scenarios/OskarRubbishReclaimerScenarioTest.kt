package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ncc.cards.OskarRubbishReclaimer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Oskar, Rubbish Reclaimer — "Whenever you discard a nonland card, you may cast it from your graveyard."
 *
 * A card that isn't in the graveyard isn't cast from anywhere else.
 */
class OskarRubbishReclaimerScenarioTest : FunSpec({

    val bear = card("Discarded Test Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }
    val rummage = card("Test Rummage") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discard(1) }
    }
    val exileInstead = card("Test Graveyard Hate") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        replacementEffect(RedirectZoneChange(newDestination = Zone.EXILE, appliesTo = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD)))
    }

    /** Discard a bear with Oskar, Rubbish Reclaimer on the battlefield, saying yes to everything; the bear comes back. */
    fun GameTestDriver.discardsABear(hate: Boolean): EntityId {
        registerCards(TestCards.all + listOf(OskarRubbishReclaimer, bear, rummage, exileInstead))
        initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        putCreatureOnBattlefield(player1, "Oskar, Rubbish Reclaimer")
        if (hate) putPermanentOnBattlefield(player1, "Test Graveyard Hate")
        val discarded = putCardInHand(player1, "Discarded Test Bear")
        val spell = putCardInHand(player1, "Test Rummage")
        giveMana(player1, Color.BLACK, 1)
        castSpell(player1, spell)
        repeat(40) {
            when (val decision = pendingDecision) {
                is SelectCardsDecision -> submitCardSelection(decision.playerId, listOf(discarded))
                is YesNoDecision -> submitYesNo(decision.playerId, true)
                null -> if (state.stack.isEmpty()) return discarded else bothPass()
                else -> autoResolveDecision()
            }
        }
        return discarded
    }

    fun GameTestDriver.canCast(card: EntityId): Boolean = LegalActionEnumerator.create(cardRegistry)
        .enumerate(state, player1).any { (it.action as? CastSpell)?.cardId == card }

    test("the discarded card is cast from the graveyard") {
        val driver = GameTestDriver()
        val card = driver.discardsABear(hate = false)
        (card in driver.state.getBattlefield()) shouldBe true
    }

    test("a card discarded into exile isn't cast") {
        val driver = GameTestDriver()
        val card = driver.discardsABear(hate = true)
        driver.canCast(card) shouldBe false
        (card in driver.state.getExile(driver.player1)) shouldBe true
    }
})
