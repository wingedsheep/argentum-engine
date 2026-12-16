package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.JhoiraOfTheGhitu
import com.wingedsheep.mtg.sets.definitions.plc.cards.GiantDustwasp
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Jhoira of the Ghitu — {1}{U}{R} Legendary Creature — Human Wizard 2/2 (Future Sight).
 *
 * "{2}, Exile a nonland card from your hand: Put four time counters on the exiled card. If it
 * doesn't have suspend, it gains suspend."
 *
 * The card is exiled as a cost, so the ability reads it back with `CardSource.ExiledAsCost`. A card
 * without suspend gains it: four upkeeps later its owner casts it for free, and a creature has haste.
 * A card that already has suspend (Giant Dustwasp, printed Suspend 4) just gets the four counters and
 * counts down once per upkeep — not twice.
 */
class JhoiraOfTheGhituScenarioTest : FunSpec({

    val abilityId = JhoiraOfTheGhitu.activatedAbilities.first().id

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(JhoiraOfTheGhitu, GiantDustwasp))
        initMirrorMatch(deck = Deck.of("Island" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.counters(id: EntityId, type: CounterType) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    fun GameTestDriver.activateJhoira(owner: EntityId, jhoira: EntityId, card: EntityId) {
        giveColorlessMana(owner, 2)
        submit(
            ActivateAbility(
                playerId = owner,
                sourceId = jhoira,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(exiledCards = listOf(card)),
            )
        ).outcome shouldBe Outcome.Done
        bothPass()
    }

    /** Advance to the owner's next upkeep and let the suspend countdown trigger resolve. */
    fun GameTestDriver.ownersNextUpkeep(owner: EntityId) {
        do {
            passPriorityUntil(Step.PRECOMBAT_MAIN)
            passPriorityUntil(Step.UPKEEP)
        } while (activePlayer != owner)
        bothPass()
    }

    test("a card without suspend gains it with four time counters and is cast free with haste") {
        val d = driver()
        val owner = d.activePlayer!!

        val jhoira = d.putPermanentOnBattlefield(owner, "Jhoira of the Ghitu")
        val courser = d.putCardInHand(owner, "Centaur Courser")

        d.activateJhoira(owner, jhoira, courser)

        d.getExile(owner).contains(courser) shouldBe true
        d.counters(courser, CounterType.TIME) shouldBe 4
        d.state.getEntity(courser)?.has<SuspendedComponent>() shouldBe true

        repeat(3) { d.ownersNextUpkeep(owner) }
        d.counters(courser, CounterType.TIME) shouldBe 1

        d.ownersNextUpkeep(owner)
        d.counters(courser, CounterType.TIME) shouldBe 0
        d.bothPass() // the last-counter cast trigger
        d.submitYesNo(owner, true)
        d.bothPass() // the creature spell resolves

        d.findPermanent(owner, "Centaur Courser") shouldBe courser
        d.state.projectedState.hasKeyword(courser, Keyword.HASTE) shouldBe true
    }

    test("a card that already has suspend just gets four time counters and counts down once per upkeep") {
        val d = driver()
        val owner = d.activePlayer!!

        val jhoira = d.putPermanentOnBattlefield(owner, "Jhoira of the Ghitu")
        val dustwasp = d.putCardInHand(owner, "Giant Dustwasp")

        d.activateJhoira(owner, jhoira, dustwasp)

        d.getExile(owner).contains(dustwasp) shouldBe true
        d.counters(dustwasp, CounterType.TIME) shouldBe 4
        d.state.getEntity(dustwasp)?.has<SuspendedComponent>() shouldBe true

        d.ownersNextUpkeep(owner)
        d.counters(dustwasp, CounterType.TIME) shouldBe 3
        d.state.getEntity(dustwasp)?.has<SuspendedComponent>() shouldBe true
    }
})
