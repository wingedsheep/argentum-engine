package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

/**
 * A player's mana sources are found once per state and handed to every later question about it. One
 * search answers for any payment only while no source cares what its mana is spent on.
 */
class ManaSourceReuseTest : FunSpec({

    val beastCaller = card("Test Beast Caller") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.GREEN, 1, restriction = ManaRestriction.CreatureSpellsOnly)
            manaAbility = true
        }
    }

    val creatureSpell = SpellPaymentContext(isCreature = true)
    val instantSpell = SpellPaymentContext(isInstantOrSorcery = true)

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + beastCaller)
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("one state is searched once, whatever is being paid for") {
        val driver = driver()
        val you = driver.activePlayer!!
        val forest = driver.putLandOnBattlefield(you, "Forest")
        val solver = ManaSolver(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = driver.cardRegistry))

        val found = solver.findAvailableManaSources(driver.state, you)
        found.map { it.entityId } shouldBe listOf(forest)
        solver.findAvailableManaSources(driver.state, you) shouldBeSameInstanceAs found
        solver.findAvailableManaSources(driver.state, you, creatureSpell) shouldBeSameInstanceAs found
    }

    test("the next state and the other player are searched for themselves") {
        val driver = driver()
        val you = driver.activePlayer!!
        val forest = driver.putLandOnBattlefield(you, "Forest")
        val solver = ManaSolver(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = driver.cardRegistry))
        solver.findAvailableManaSources(driver.state, you).size shouldBe 1

        solver.findAvailableManaSources(driver.state, driver.state.turnOrder.single { it != you }) shouldBe emptyList()
        val tapped = driver.state.updateEntity(forest) { it.with(TappedComponent) }
        solver.findAvailableManaSources(tapped, you) shouldBe emptyList()
    }

    test("mana for creature spells only is offered to those payments and no others, in any order") {
        val driver = driver()
        val you = driver.activePlayer!!
        val forest = driver.putLandOnBattlefield(you, "Forest")
        val caller = driver.putCreatureOnBattlefield(you, "Test Beast Caller")
        driver.removeSummoningSickness(caller)
        val solver = ManaSolver(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = driver.cardRegistry))
        fun sources(payment: SpellPaymentContext?) =
            solver.findAvailableManaSources(driver.state, you, payment).map { it.entityId }

        repeat(2) {
            sources(instantSpell) shouldBe listOf(forest)
            sources(creatureSpell) shouldContainExactlyInAnyOrder listOf(forest, caller)
            sources(null) shouldContainExactlyInAnyOrder listOf(forest, caller)
        }
    }
})
