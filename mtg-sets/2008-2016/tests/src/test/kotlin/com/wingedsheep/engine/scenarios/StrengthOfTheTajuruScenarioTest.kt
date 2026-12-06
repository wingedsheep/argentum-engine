package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Strength of the Tajuru (WWK #113) — {X}{G}{G} Instant, multikicker {1}. "Choose target creature,
 * then choose another target creature for each time this spell was kicked. Put X +1/+1 counters on
 * each of them."
 *
 * The kick count is announced with X, before targets, so it sets how many creatures the cast takes.
 */
class StrengthOfTheTajuruScenarioTest : FunSpec({

    fun setup(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all)
        it.initMirrorMatch(Deck.of("Forest" to 40))
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.plusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("kicked twice with X=2: three creatures each get two +1/+1 counters") {
        val d = setup()
        val player = d.activePlayer!!
        val opponent = d.getOpponent(player)
        repeat(6) { d.putLandOnBattlefield(player, "Forest") }
        val a = d.putCreatureOnBattlefield(player, "Grizzly Bears")
        val b = d.putCreatureOnBattlefield(player, "Grizzly Bears")
        val c = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val spell = d.putCardInHand(player, "Strength of the Tajuru")

        val kickedTwice = d.legalActions(player).single {
            val cast = it.action as? CastSpell
            cast?.cardId == spell && cast.declaredCostSlot == ChoiceSlot.KICKED && cast.declaredCostTimes == 2
        }
        kickedTwice.minTargets shouldBe 3
        kickedTwice.targetCount shouldBe 3

        d.submit(
            CastSpell(
                player, spell,
                targets = listOf(ChosenTarget.Permanent(a), ChosenTarget.Permanent(b), ChosenTarget.Permanent(c)),
                xValue = 2,
                declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 2,
            )
        ).outcome shouldBe Outcome.Done
        d.bothPass()

        d.plusCounters(a) shouldBe 2
        d.plusCounters(b) shouldBe 2
        d.plusCounters(c) shouldBe 2
    }

    test("unkicked: exactly one target creature") {
        val d = setup()
        val player = d.activePlayer!!
        repeat(5) { d.putLandOnBattlefield(player, "Forest") }
        val a = d.putCreatureOnBattlefield(player, "Grizzly Bears")
        val b = d.putCreatureOnBattlefield(player, "Grizzly Bears")
        val spell = d.putCardInHand(player, "Strength of the Tajuru")

        d.submitExpectFailure(
            CastSpell(player, spell, targets = listOf(ChosenTarget.Permanent(a), ChosenTarget.Permanent(b)), xValue = 3)
        )
        d.submit(CastSpell(player, spell, targets = listOf(ChosenTarget.Permanent(a)), xValue = 3))
            .outcome shouldBe Outcome.Done
        d.bothPass()

        d.plusCounters(a) shouldBe 3
        d.plusCounters(b) shouldBe 0
    }
})
