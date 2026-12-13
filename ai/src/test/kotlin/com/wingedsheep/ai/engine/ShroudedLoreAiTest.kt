package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ice.cards.ForgottenLore
import com.wingedsheep.mtg.sets.definitions.plc.cards.ShroudedLore
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Shrouded Lore for the AI: the card a do-while loop collected and then moved to hand reads as a
 * return from the graveyard, and each seat answers the loop's two questions sensibly.
 */
class ShroudedLoreAiTest : FunSpec({

    val cards = TestCards.all + ShroudedLore

    val blank = card("Blank Lore") {
        manaCost = "{B}"; typeLine = "Sorcery"
        metadata { rarity = ShroudedLore.metadata.rarity }
    }

    /** Shrouded Lore has just resolved up to the opponent's first choice, with [names] in the graveyard. */
    fun board(vararg names: String): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply {
            registerCards(cards)
            initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val graveyard = names.map { d.putCardInGraveyard(d.player1, it) }
        val spell = d.putCardInHand(d.player1, ShroudedLore.name)
        repeat(2) { d.putLandOnBattlefield(d.player1, "Swamp") }
        repeat(3) { d.putLandOnBattlefield(d.player1, "Plains") }
        d.giveMana(d.player1, Color.BLACK, 1)
        d.castSpell(d.player1, spell, targets = listOf(d.player2)).error shouldBe null
        d.bothPass()
        return d to graveyard
    }

    fun ai(player: EntityId) =
        AIPlayer.create(CardRegistry().apply { register(cards) }, player, AiProfile.LIVE)

    test("the last card a loop collected, put into our hand, reads as recursion") {
        for (lore in listOf(ShroudedLore, ForgottenLore)) {
            val reading = AiReadingAudit.read(lore)
            withClue("$reading") { reading.readFully shouldBe true }
            CardIntentAnalyzer.analyze(lore).tags shouldContain IntentTag.RECURSION
        }
        LimitedCardRater.heuristicRate(ShroudedLore) shouldBeGreaterThan LimitedCardRater.heuristicRate(blank)
    }

    test("choosing from the opponent's graveyard, the AI gives back the worse card") {
        val (d, graveyard) = board("Serra Angel", "Savannah Lions")
        val decision = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        ai(d.player2).respondToDecision(d.state, decision)
            .shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldBe listOf(graveyard[1])
    }

    test("the AI pays for another choice when a better card is left, and keeps the best one") {
        for ((first, pays) in listOf(1 to true, 0 to false)) {
            val (d, graveyard) = board("Serra Angel", "Savannah Lions")
            d.submitCardSelection(d.player2, listOf(graveyard[first]))
            val decision = d.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            withClue("chosen first: ${d.getCardName(graveyard[first])}") {
                ai(d.player1).respondToDecision(d.state, decision)
                    .shouldBeInstanceOf<YesNoResponse>().choice shouldBe pays
            }
        }
    }

    test("the AI doesn't pay again once every card has been chosen") {
        val (d, graveyard) = board("Savannah Lions", "Serra Angel")
        d.submitCardSelection(d.player2, listOf(graveyard[0]))
        d.submitYesNo(d.player1, true)
        d.submitManaAutoPayOrDecline(d.player1, autoPay = true)
        val decision = d.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        ai(d.player1).respondToDecision(d.state, decision)
            .shouldBeInstanceOf<YesNoResponse>().choice shouldBe false
    }
})
