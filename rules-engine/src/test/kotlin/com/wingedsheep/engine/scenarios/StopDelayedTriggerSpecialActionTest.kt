package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DelayedTriggerStoppedEvent
import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * The CR 116.2c special action on [DelayedTriggerStopCost] — "It deals an additional 3 damage to
 * that player or planeswalker at the beginning of your next upkeep step unless that player or that
 * planeswalker's controller pays {U} before that step" (Quenchable Fire) — pinned against the
 * card's rulings:
 *
 *  - paying is a special action the named payer may take any time they have priority: no stack,
 *    the payer keeps priority, and the delayed trigger is gone, so it never triggers;
 *  - only the payer may take it (not the caster), and only once;
 *  - unpaid, the trigger fires at the caster's next upkeep, and once it has triggered there is
 *    nothing left to pay for;
 *  - a planeswalker's payer is its controller, and nobody once it has left the battlefield.
 */
class StopDelayedTriggerSpecialActionTest : FunSpec({
    val quench = card("Test Quench") { manaCost = "{0}"; typeLine = "Sorcery"
        spell {
            val victim = target(Targets.PlayerOrPlaneswalker)
            effect = Effects.DealDamage(3, victim) then Effects.CreateDelayedTrigger(
                step = Step.UPKEEP, fireOnPlayer = EffectTarget.PlayerRef(Player.You),
                timing = DelayedTriggerTiming.NEXT_TURN, effect = Effects.DealDamage(3, victim),
                stopCost = DelayedTriggerStopCost(ManaCost.parse("{U}"), payer = victim),
            )
        } }
    val walker = card("Test Quench Walker") { manaCost = "{3}"; typeLine = "Legendary Planeswalker — Test"
        startingLoyalty = 7
        loyaltyAbility(0) { effect = Effects.GainLife(1) } }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(quench, walker))
        initMirrorMatch(Deck.of("Island" to 40)); passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.stopOffers(p: EntityId) = legalActions(p).filter { it.actionType == "StopDelayedTrigger" }
    fun GameTestDriver.quench(caster: EntityId, victim: EntityId) {
        castSpell(caster, putCardInHand(caster, "Test Quench"), listOf(victim)).error shouldBe null
        bothPass()
    }
    fun GameTestDriver.walker(p: EntityId): EntityId =
        putPermanentOnBattlefield(p, "Test Quench Walker").also { pw ->
            replaceState(state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 7)) })
        }
    fun GameTestDriver.loyalty(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    test("unpaid, the additional 3 damage lands at the caster's next upkeep, and can't be stopped once triggered") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putLandOnBattlefield(opp, "Island")
        d.quench(me, opp)
        d.getLifeTotal(opp) shouldBe 17
        d.state.delayedTriggers shouldHaveSize 1

        d.passPriorityUntil(Step.UPKEEP, activePlayer = me)
        withClue("the trigger has left the waiting list as it triggered") { d.state.delayedTriggers.shouldBeEmpty() }
        withClue("so there is nothing left to pay for") { d.stopOffers(opp).shouldBeEmpty() }
        d.bothPass()
        d.getLifeTotal(opp) shouldBe 14
    }

    test("paying {U} is a special action: no stack, priority kept, mana spent, and no damage at upkeep") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val island = d.putLandOnBattlefield(opp, "Island")
        d.quench(me, opp)
        d.passPriority(me)
        d.state.priorityPlayerId shouldBe opp

        val offer = d.stopOffers(opp).single()
        offer.affordable shouldBe true
        offer.manaCostString shouldBe "{U}"
        val result = d.submitSuccess(offer.action)
        result.events.filterIsInstance<DelayedTriggerStoppedEvent>().single().playerId shouldBe opp
        withClue("nothing went on the stack") { d.state.stack.shouldBeEmpty() }
        withClue("the payer keeps priority") { d.state.priorityPlayerId shouldBe opp }
        withClue("the Island paid the {U}") { d.isTapped(island) shouldBe true }
        withClue("the trigger is gone, so it is offered only once") {
            d.state.delayedTriggers.shouldBeEmpty()
            d.stopOffers(opp).shouldBeEmpty()
        }

        d.passPriorityUntil(Step.UPKEEP, activePlayer = me)
        d.bothPass()
        d.getLifeTotal(opp) shouldBe 17
    }

    test("only the targeted player may pay — not the caster — and only with priority") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putLandOnBattlefield(me, "Island"); d.putLandOnBattlefield(opp, "Island")
        d.quench(me, opp)
        val id = d.state.delayedTriggers.single().id
        d.stopOffers(me).shouldBeEmpty()
        d.submit(StopDelayedTrigger(me, id)).error.shouldNotBeNull()
        withClue("the opponent hasn't got priority yet") {
            d.stopOffers(opp).shouldBeEmpty()
            d.submit(StopDelayedTrigger(opp, id)).error.shouldNotBeNull()
        }
    }

    test("the offer is listed unaffordable without the mana, and paying it then fails") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.quench(me, opp)
        d.passPriority(me)
        val offer = d.stopOffers(opp).single()
        offer.affordable shouldBe false
        d.submit(offer.action).error.shouldNotBeNull()
    }

    test("a planeswalker's controller pays, and nobody can once it has left the battlefield") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putLandOnBattlefield(opp, "Island")
        val pw = d.walker(opp)
        d.quench(me, pw)
        d.loyalty(pw) shouldBe 4
        d.passPriority(me)
        d.stopOffers(opp) shouldHaveSize 1
        d.stopOffers(me).shouldBeEmpty()

        // The walker leaves: "that planeswalker's controller" names nobody any more.
        d.moveToGraveyard(pw)
        d.stopOffers(opp).shouldBeEmpty()
    }

    test("a paid-off planeswalker keeps its loyalty at the caster's upkeep") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putLandOnBattlefield(opp, "Island")
        val pw = d.walker(opp)
        d.quench(me, pw)
        d.passPriority(me)
        d.submitSuccess(d.stopOffers(opp).single().action)
        d.passPriorityUntil(Step.UPKEEP, activePlayer = me)
        d.bothPass()
        d.state.getEntity(pw)?.get<CardComponent>().shouldNotBeNull()
        d.loyalty(pw) shouldBe 4
    }

    test("unpaid, the planeswalker takes the additional 3 at the caster's upkeep") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val pw = d.walker(opp)
        d.quench(me, pw)
        d.passPriorityUntil(Step.UPKEEP, activePlayer = me)
        d.bothPass()
        d.loyalty(pw) shouldBe 1
    }
})
