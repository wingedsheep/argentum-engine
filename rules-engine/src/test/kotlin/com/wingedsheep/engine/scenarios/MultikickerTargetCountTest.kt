package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * A spell's target count read off its own declared optional-cost count — "choose any target, then
 * choose another target for each time this spell was kicked" (Comet Storm). The kick count is
 * announced before targets (CR 601.2b, then 601.2c), so `CastChoice(KICKED)` must read the
 * declaration while the card is still in hand: in the enumerator's per-variant target bounds and in
 * cast validation, not only once the spell is on the stack.
 */
class MultikickerTargetCountTest : FunSpec({
    val storm = card("Test Kicked Storm") {
        manaCost = "{R}"
        typeLine = "Instant"
        keywordAbility(KeywordAbility.multikicker("{1}"))
        spell {
            target(Targets.AnyExactly(DynamicAmounts.castChoice(ChoiceSlot.KICKED) + 1))
            effect = Effects.ForEachTarget(Effects.DealDamage(2, EffectTarget.ContextTarget(0)))
        }
    }

    fun setup(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(storm))
        it.initMirrorMatch(Deck.of("Mountain" to 40))
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("each cast variant is offered exactly one more target than its kick count") {
        val d = setup()
        val player = d.activePlayer!!
        repeat(3) { d.putLandOnBattlefield(player, "Mountain") }
        val opponent = d.getOpponent(player)
        repeat(2) { d.putCreatureOnBattlefield(opponent, "Grizzly Bears") }
        val spell = d.putCardInHand(player, storm.name)

        val offers = d.legalActions(player).filter { (it.action as? CastSpell)?.cardId == spell }
        fun boundsFor(times: Int?) = offers.single {
            val cast = it.action as CastSpell
            if (times == null) cast.declaredCostSlot == null else
                cast.declaredCostSlot == ChoiceSlot.KICKED && cast.declaredCostTimes == times
        }.let { it.minTargets to it.targetCount }

        boundsFor(null) shouldBe (1 to 1)
        boundsFor(1) shouldBe (2 to 2)
        boundsFor(2) shouldBe (3 to 3)
    }

    test("a kick count needing more targets than the board holds is not offered") {
        val d = setup()
        val player = d.activePlayer!!
        // Mana for four kicks, so only the target count can rule the variant out.
        repeat(6) { d.putLandOnBattlefield(player, "Mountain") }
        val opponent = d.getOpponent(player)
        repeat(2) { d.putCreatureOnBattlefield(opponent, "Grizzly Bears") }
        val spell = d.putCardInHand(player, storm.name)

        // Two creatures and two players: four legal targets in all.
        val kickCounts = d.legalActions(player)
            .mapNotNull { it.action as? CastSpell }
            .filter { it.cardId == spell && it.declaredCostSlot == ChoiceSlot.KICKED }
            .map { it.declaredCostTimes }
        (3 in kickCounts) shouldBe true
        (4 in kickCounts) shouldBe false
    }

    test("kicked twice: three distinct targets are accepted and each is dealt damage") {
        val d = setup()
        val player = d.activePlayer!!
        repeat(3) { d.putLandOnBattlefield(player, "Mountain") }
        val opponent = d.getOpponent(player)
        val bears = List(2) { d.putCreatureOnBattlefield(opponent, "Grizzly Bears") }
        val spell = d.putCardInHand(player, storm.name)

        d.submit(
            CastSpell(
                player, spell,
                targets = bears.map { ChosenTarget.Permanent(it) } + ChosenTarget.Player(opponent),
                declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 2,
            )
        ).outcome shouldBe Outcome.Done
        d.bothPass()

        d.getLifeTotal(opponent) shouldBe 18
        d.getGraveyard(opponent).filter { it in bears } shouldContainExactlyInAnyOrder bears
    }

    test("a target count that doesn't match the declared kick count is rejected") {
        val d = setup()
        val player = d.activePlayer!!
        repeat(3) { d.putLandOnBattlefield(player, "Mountain") }
        val opponent = d.getOpponent(player)
        val bears = List(2) { d.putCreatureOnBattlefield(opponent, "Grizzly Bears") }
        val spell = d.putCardInHand(player, storm.name)
        val two = bears.map { ChosenTarget.Permanent(it) }

        // Kicked twice needs three targets, not two.
        d.submitExpectFailure(
            CastSpell(player, spell, targets = two, declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 2)
        ).outcome shouldNotBe Outcome.Done
        // Kicked twice needs three targets, not four.
        d.submitExpectFailure(
            CastSpell(
                player, spell,
                targets = two + ChosenTarget.Player(opponent) + ChosenTarget.Player(player),
                declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 2,
            )
        ).outcome shouldNotBe Outcome.Done
        // Unkicked takes exactly one.
        d.submitExpectFailure(CastSpell(player, spell, targets = two)).outcome shouldNotBe Outcome.Done
        // Kicked once with the same target twice isn't two targets.
        d.submitExpectFailure(
            CastSpell(player, spell, targets = listOf(two[0], two[0]), declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 1)
        ).outcome shouldNotBe Outcome.Done

        // Unkicked with one target resolves against just that one.
        d.submit(CastSpell(player, spell, targets = listOf(ChosenTarget.Player(opponent)))).outcome shouldBe Outcome.Done
        d.bothPass()
        d.getLifeTotal(opponent) shouldBe 18
        bears.forEach { d.getPermanents(opponent).contains(it) shouldBe true }
    }
})
