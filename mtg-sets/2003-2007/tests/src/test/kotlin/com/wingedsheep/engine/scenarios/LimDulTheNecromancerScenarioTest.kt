package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.LimDulTheNecromancer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Lim-Dûl the Necromancer (TSP #114) — the opponent's dead creature returns under your control for
 * {1}{B} as a Zombie on top of its own types, but only "if it's a creature"; {1}{B} regenerates a Zombie.
 */
class LimDulTheNecromancerScenarioTest : FunSpec({
    val relic = card("Test Idle Relic") {
        manaCost = "{3}"
        typeLine = "Artifact"
    }
    val animate = card("Test Animate") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Permanent)
            effect = Effects.BecomeCreature(t, power = 2, toughness = 2)
        }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(LimDulTheNecromancer, relic, animate))
        it.initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
        it.putCreatureOnBattlefield(it.activePlayer!!, LimDulTheNecromancer.name)
    }

    fun GameTestDriver.cast(name: String, target: EntityId) {
        val p = activePlayer!!
        castSpellWithTargets(p, putCardInHand(p, name), listOf(ChosenTarget.Permanent(target))).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.bolt(target: EntityId) {
        giveMana(activePlayer!!, Color.RED, 1)
        cast("Lightning Bolt", target)
    }

    /** Resolves the trigger on the stack and answers its may-pay with {1}{B} available. */
    fun GameTestDriver.answerTrigger(pay: Boolean) {
        val p = activePlayer!!
        giveMana(p, Color.BLACK, 2)
        bothPass()
        submitYesNo(p, pay)
    }

    fun GameTestDriver.regenerate(target: EntityId) = submit(
        ActivateAbility(
            activePlayer!!,
            findPermanent(activePlayer!!, LimDulTheNecromancer.name)!!,
            LimDulTheNecromancer.activatedAbilities.single().id,
            listOf(ChosenTarget.Permanent(target)),
        )
    )

    test("a dead creature returns under your control as a Zombie in addition to its types, and can be regenerated") {
        val d = driver()
        val p = d.activePlayer!!
        val courser = d.putCreatureOnBattlefield(d.getOpponent(p), "Centaur Courser")

        d.bolt(courser)
        d.answerTrigger(pay = true)

        d.findPermanent(p, "Centaur Courser") shouldBe courser
        d.state.projectedState.getController(courser) shouldBe p
        d.state.projectedState.getSubtypes(courser) shouldContainAll setOf("Centaur", "Zombie")

        d.giveMana(p, Color.BLACK, 2)
        d.regenerate(courser).error shouldBe null
        d.bothPass()
        d.bolt(courser)
        d.findPermanent(p, "Centaur Courser") shouldBe courser
        d.isTapped(courser) shouldBe true
    }

    test("an artifact that was only animated returns as itself, not a Zombie") {
        val d = driver()
        val p = d.activePlayer!!
        val relicId = d.putPermanentOnBattlefield(d.getOpponent(p), relic.name)

        d.cast(animate.name, relicId)
        d.bolt(relicId)
        d.answerTrigger(pay = true)

        d.findPermanent(p, relic.name) shouldBe relicId
        d.state.projectedState.isCreature(relicId) shouldBe false
        d.state.projectedState.getSubtypes(relicId) shouldNotContain "Zombie"
        d.giveMana(p, Color.BLACK, 2)
        d.regenerate(relicId).error.shouldNotBeNull()
    }

    test("declining leaves the card in its owner's graveyard") {
        val d = driver()
        val p = d.activePlayer!!
        val opponent = d.getOpponent(p)
        val courser = d.putCreatureOnBattlefield(opponent, "Centaur Courser")

        d.bolt(courser)
        d.answerTrigger(pay = false)

        d.getGraveyard(opponent) shouldContain courser
    }

    test("your own creature dying doesn't trigger it") {
        val d = driver()
        val p = d.activePlayer!!
        val courser = d.putCreatureOnBattlefield(p, "Centaur Courser")

        d.bolt(courser)

        d.getGraveyard(p) shouldContain courser
        d.state.stack.isEmpty() shouldBe true
        d.state.pendingDecision shouldBe null
    }
})
