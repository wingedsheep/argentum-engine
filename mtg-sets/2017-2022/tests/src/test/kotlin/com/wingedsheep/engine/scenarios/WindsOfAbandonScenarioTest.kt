package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mh1.cards.WindsOfAbandon
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe

class WindsOfAbandonScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + WindsOfAbandon)
        initMirrorMatch(deck = Deck.of("Plains" to 60), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun plainsControlledBy(d: GameTestDriver, playerId: EntityId): List<EntityId> =
        d.state.getBattlefield().filter { id ->
            d.state.getEntity(id)?.get<CardComponent>()?.name == "Plains" &&
                d.state.projectedState.getController(id) == playerId
        }

    fun resolve(d: GameTestDriver): List<SelectCardsDecision> {
        val asked = mutableListOf<SelectCardsDecision>()
        var safety = 0
        while (safety++ < 40) {
            when (val pending = d.state.pendingDecision) {
                is SelectCardsDecision -> {
                    asked += pending
                    d.submitCardSelection(pending.playerId, pending.options.take(pending.maxSelections))
                }
                else -> if (d.state.stack.isNotEmpty()) d.bothPass() else break
            }
        }
        return asked
    }

    test("single target: exiles the creature and its controller fetches one tapped basic land") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val victim = d.putCreatureOnBattlefield(opp, "Centaur Courser")

        val winds = d.putCardInHand(me, "Winds of Abandon")
        d.giveMana(me, Color.WHITE, 2)
        d.castSpell(me, winds, targets = listOf(victim)).error shouldBe null

        val asked = resolve(d)

        asked.map { it.playerId } shouldBe listOf(opp)
        asked.single().maxSelections shouldBe 1
        d.state.getZone(opp, Zone.EXILE) shouldContain victim
        val fetched = plainsControlledBy(d, opp)
        fetched.size shouldBe 1
        d.isTapped(fetched.single()) shouldBe true
        plainsControlledBy(d, me).size shouldBe 0
    }

    test("overloaded: exiles each creature you don't control, and each controller fetches one land per creature") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val first = d.putCreatureOnBattlefield(opp, "Centaur Courser")
        val second = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        val winds = d.putCardInHand(me, "Winds of Abandon")
        d.giveMana(me, Color.WHITE, 6)
        d.submit(
            CastSpell(
                me, winds, emptyList(),
                paymentStrategy = PaymentStrategy.FromPool,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.OVERLOAD,
            )
        ).error shouldBe null

        val asked = resolve(d)

        asked.map { it.playerId } shouldBe listOf(opp)
        asked.single().maxSelections shouldBe 2
        d.state.getZone(opp, Zone.EXILE) shouldContainAll listOf(first, second)
        d.state.getBattlefield() shouldContain mine
        val fetched = plainsControlledBy(d, opp)
        fetched.size shouldBe 2
        fetched.all { d.isTapped(it) } shouldBe true
        plainsControlledBy(d, me).size shouldBe 0
    }
})
