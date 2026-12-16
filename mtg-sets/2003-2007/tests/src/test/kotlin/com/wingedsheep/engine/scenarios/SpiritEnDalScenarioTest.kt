package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.SpiritEnDal
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Spirit en-Dal — {2}{W} 2/1 Creature — Spirit.
 *
 * "Shadow / Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until
 *  end of turn. (Activate only during your upkeep and only once each turn.)"
 *
 * Forecast is composed, not a keyword: a hand-zone reveal ability limited to your own upkeep and to
 * once each turn. These tests pin each of those limits.
 */
class SpiritEnDalScenarioTest : FunSpec({

    val forecast = SpiritEnDal.activatedAbilities.single()

    fun GameTestDriver.forecastOnto(player: EntityId, spirit: EntityId, target: EntityId) =
        ActivateAbility(player, spirit, forecast.id, listOf(ChosenTarget.Permanent(target)))

    fun GameTestDriver.hasShadow(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.SHADOW)

    test("during your upkeep it reveals from hand, grants shadow until end of turn, and only once") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + SpiritEnDal)
            initMirrorMatch(deck = Deck.of("Plains" to 40))
        }
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val spirit = d.putCardInHand(me, SpiritEnDal.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")

        d.passPriorityUntil(Step.UPKEEP, opp)
        d.passPriorityUntil(Step.UPKEEP, me)

        d.giveMana(me, Color.WHITE, 2)
        val result = d.submit(d.forecastOnto(me, spirit, bears))
        result.outcome shouldBe Outcome.Done
        result.events.filterIsInstance<CardsRevealedEvent>().single().cardIds shouldBe listOf(spirit)
        d.bothPass()

        d.hasShadow(bears) shouldBe true
        d.getHand(me) shouldContain spirit

        // Once each turn: a second activation in the same upkeep is refused.
        d.giveMana(me, Color.WHITE, 2)
        d.submitExpectFailure(d.forecastOnto(me, spirit, bears))

        // Until end of turn: the shadow is gone by the opponent's turn.
        d.passPriorityUntil(Step.UPKEEP, opp)
        d.hasShadow(bears) shouldBe false
    }

    test("it can't be activated outside your upkeep, but works again next upkeep") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + SpiritEnDal)
            initMirrorMatch(deck = Deck.of("Plains" to 40))
        }
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val spirit = d.putCardInHand(me, SpiritEnDal.name)
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        // Your own main phase: not your upkeep.
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        d.giveMana(me, Color.WHITE, 2)
        d.submitExpectFailure(d.forecastOnto(me, spirit, bears))
        d.hasShadow(bears) shouldBe false

        // The opponent's upkeep: an upkeep, but not yours.
        d.passPriorityUntil(Step.UPKEEP, opp)
        d.passPriority(opp) // hand priority to us inside the opponent's upkeep
        d.priorityPlayer shouldBe me
        d.state.step shouldBe Step.UPKEEP
        d.giveMana(me, Color.WHITE, 2)
        d.submitExpectFailure(d.forecastOnto(me, spirit, bears))
        d.hasShadow(bears) shouldBe false

        // Your next upkeep: legal, and it can target an opponent's creature.
        d.passPriorityUntil(Step.UPKEEP, me)
        d.giveMana(me, Color.WHITE, 2)
        d.submit(d.forecastOnto(me, spirit, bears)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.hasShadow(bears) shouldBe true
    }
})
