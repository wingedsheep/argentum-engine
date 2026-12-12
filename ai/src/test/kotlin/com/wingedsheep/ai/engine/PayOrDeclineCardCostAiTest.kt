package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Sacrifice it unless you [cost]" where the cost is paid with several cards, printed plainly (Cosmic
 * Larva) or as an echo: the AI pays all of it or none of it. It used to offer a single card, which the engine reads
 * as declining, so the creature died with the payment in hand.
 */
class PayOrDeclineCardCostAiTest : FunSpec({

    fun probe(size: Int, echo: Boolean) = card("Upkeep Probe") {
        manaCost = "{3}{R}"
        typeLine = "Creature — Elemental"
        power = size
        toughness = size
        val cost = Costs.pay.Sacrifice(GameObjectFilter.Creature, count = 2)
        if (echo) echo(cost) else triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            effect = Effects.PayOrSuffer(cost, SacrificeSelfEffect)
        }
    }

    fun answer(size: Int, echo: Boolean, vararg others: String): List<String?> {
        val probe = probe(size, echo)
        val d = GameTestDriver()
        d.registerCards(TestCards.all + probe)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Upkeep Probe")
        others.forEach { d.putPermanentOnBattlefield(me, it) }
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.bothPass()

        val decision = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        val response = AIPlayer.create(d.cardRegistry, me, AiProfile.LIVE).respondToDecision(d.state, decision)
        return response.shouldBeInstanceOf<CardsSelectedResponse>().selectedCards
            .map { d.state.getEntity(it)?.get<CardComponent>()?.name }
    }

    for (echo in listOf(true, false)) {
        test("the AI pays a two-creature cost in full, with the creatures worth least (echo=$echo)") {
            withClue("an 8/8 is worth two 1/1s, and the 5/5 stays home") {
                answer(8, echo, "Force of Nature", "Llanowar Elves", "Llanowar Elves") shouldBe
                    listOf("Llanowar Elves", "Llanowar Elves")
            }
        }

        test("the AI lets a small creature go rather than pay two better ones (echo=$echo)") {
            answer(1, echo, "Force of Nature", "Force of Nature") shouldBe emptyList()
        }
    }
})
