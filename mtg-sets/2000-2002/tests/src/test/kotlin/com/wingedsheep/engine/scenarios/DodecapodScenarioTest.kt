package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.apc.cards.Dodecapod
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Dodecapod (APC #134) — "If a spell or ability an opponent controls causes you to discard this
 * card, put it onto the battlefield with two +1/+1 counters on it instead of putting it into your
 * graveyard."
 */
class DodecapodScenarioTest : FunSpec({

    /** Player 1's Mind Rot makes [victim] discard a Dodecapod and a Grizzly Bears. */
    fun discard(victimIsCaster: Boolean): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + Dodecapod)
        d.initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val victim = if (victimIsCaster) d.player1 else d.player2
        val dodecapod = d.putCardInHand(victim, "Dodecapod")
        val bears = d.putCardInHand(victim, "Grizzly Bears")
        d.giveMana(d.player1, Color.BLACK, 3)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Mind Rot"), listOf(victim)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.submitCardSelection(victim, listOf(dodecapod, bears)).error shouldBe null
        return Triple(d, victim, dodecapod)
    }

    test("an opponent's discard spell puts it onto the battlefield as a 5/5 with two +1/+1 counters") {
        val (d, victim, dodecapod) = discard(victimIsCaster = false)

        d.getPermanents(victim).contains(dodecapod) shouldBe true
        d.state.getEntity(dodecapod)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
        d.state.projectedState.getPower(dodecapod) shouldBe 5
        d.state.projectedState.getToughness(dodecapod) shouldBe 5
        d.events.filterIsInstance<CardsDiscardedEvent>().any { dodecapod in it.cardIds } shouldBe true
    }

    test("its owner's own discard spell puts it into the graveyard") {
        val (d, victim, dodecapod) = discard(victimIsCaster = true)

        d.getGraveyard(victim).contains(dodecapod) shouldBe true
    }

    test("cast normally it has no counters") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + Dodecapod)
        d.initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.giveColorlessMana(d.player1, 4)
        val dodecapod = d.putCardInHand(d.player1, "Dodecapod")
        d.castSpell(d.player1, dodecapod).error shouldBe null
        d.bothPass()

        d.state.projectedState.getPower(dodecapod) shouldBe 3
    }
})
