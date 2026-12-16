package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.CentaurOmenreader
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Centaur Omenreader — {3}{G} Snow Creature — Centaur Shaman 3/3.
 * "As long as this creature is tapped, creature spells you cast cost {2} less to cast."
 *
 * The discount is a [com.wingedsheep.sdk.scripting.ModifySpellCost] gated by
 * `OnlyIf(SourceIsTapped)`: the cost calculator must evaluate the gate against the Omenreader
 * itself, so the reduction appears and disappears with its tapped state.
 */
class CentaurOmenreaderScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, CardRegistry, CostCalculator> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(CentaurOmenreader))

        val registry = CardRegistry()
        registry.register(TestCards.all)
        registry.register(CentaurOmenreader)

        val calculator = CostCalculator(registry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, registry, calculator)
    }

    test("untapped Omenreader gives no discount") {
        val (driver, registry, calculator) = setup()
        val active = driver.activePlayer!!
        driver.putCreatureOnBattlefield(active, "Centaur Omenreader")

        val courser = registry.requireCard("Centaur Courser") // {2}{G}
        calculator.calculateEffectiveCost(driver.state, courser, active).genericAmount shouldBe 2
    }

    test("tapped Omenreader makes creature spells cost {2} less") {
        val (driver, registry, calculator) = setup()
        val active = driver.activePlayer!!
        val omenreader = driver.putCreatureOnBattlefield(active, "Centaur Omenreader")
        driver.tapPermanent(omenreader)

        val courser = registry.requireCard("Centaur Courser") // {2}{G}
        calculator.calculateEffectiveCost(driver.state, courser, active).genericAmount shouldBe 0

        val forceOfNature = registry.requireCard("Force of Nature") // {3}{G}{G}
        val cost = calculator.calculateEffectiveCost(driver.state, forceOfNature, active)
        cost.genericAmount shouldBe 1
        cost.cmc shouldBe 3
    }

    test("discount ends when the Omenreader untaps") {
        val (driver, registry, calculator) = setup()
        val active = driver.activePlayer!!
        val omenreader = driver.putCreatureOnBattlefield(active, "Centaur Omenreader")
        driver.tapPermanent(omenreader)
        driver.untapPermanent(omenreader)

        val courser = registry.requireCard("Centaur Courser")
        calculator.calculateEffectiveCost(driver.state, courser, active).genericAmount shouldBe 2
    }

    test("noncreature spells are not discounted") {
        val (driver, registry, calculator) = setup()
        val active = driver.activePlayer!!
        val omenreader = driver.putCreatureOnBattlefield(active, "Centaur Omenreader")
        driver.tapPermanent(omenreader)

        val doomBlade = registry.requireCard("Doom Blade") // {1}{B} instant
        calculator.calculateEffectiveCost(driver.state, doomBlade, active).genericAmount shouldBe 1
    }

    test("opponent's creature spells are not discounted") {
        val (driver, registry, calculator) = setup()
        val active = driver.activePlayer!!
        val opponent = driver.getOpponent(active)
        val omenreader = driver.putCreatureOnBattlefield(active, "Centaur Omenreader")
        driver.tapPermanent(omenreader)

        val courser = registry.requireCard("Centaur Courser")
        calculator.calculateEffectiveCost(driver.state, courser, opponent).genericAmount shouldBe 2
    }
})
