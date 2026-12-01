package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.ManaSymbolKind
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `CardPredicate.HasManaSymbolInCost` reads the printed mana cost's symbols by [ManaSymbolKind].
 * Rage Extractor's ruling is the PHYREXIAN spec: "any Phyrexian mana symbol in its mana cost,
 * regardless of that symbol's color or how the cost was paid" — so a hybrid Phyrexian `{R/G/P}`
 * counts too (CR 107.4f), while a plain hybrid `{R/G}` or a coloured pip does not.
 */
class HasManaSymbolInCostPredicateTest : FunSpec({

    fun artifact(name: String, cost: String) = card(name) {
        manaCost = cost
        typeLine = "Artifact"
    }

    val phyrexian = artifact("Phyrexian Trinket", "{4}{R/P}")
    val hybridPhyrexian = artifact("Hybrid Phyrexian Trinket", "{R/G/P}")
    val hybrid = artifact("Hybrid Trinket", "{R/G}")
    val colored = artifact("Red Trinket", "{1}{R}")
    val withX = artifact("X Trinket", "{X}{R}")
    val noCost = artifact("Costless Trinket", "")

    val phyrexianFilter = GameObjectFilter.Any.hasPhyrexianManaSymbol()
    val xFilter = GameObjectFilter.Any.hasXInManaCost()

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(phyrexian, hybridPhyrexian, hybrid, colored, withX, noCost))
        initMirrorMatch(Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.matches(entity: EntityId, asker: EntityId, filter: GameObjectFilter) =
        services.predicateEvaluator.matches(
            state, state.projectedState, entity, filter, PredicateContext(controllerId = asker)
        )

    test("Phyrexian and hybrid Phyrexian pips match PHYREXIAN") {
        val d = driver(); val me = d.activePlayer!!
        for (c in listOf(phyrexian, hybridPhyrexian)) {
            d.matches(d.putCardOnTopOfLibrary(me, c.name), me, phyrexianFilter) shouldBe true
        }
    }

    test("hybrid, coloured, {X} and empty costs don't match PHYREXIAN") {
        val d = driver(); val me = d.activePlayer!!
        for (c in listOf(hybrid, colored, withX, noCost)) {
            d.matches(d.putCardOnTopOfLibrary(me, c.name), me, phyrexianFilter) shouldBe false
        }
    }

    test("X matches only a printed {X}") {
        val d = driver(); val me = d.activePlayer!!
        d.matches(d.putCardOnTopOfLibrary(me, withX.name), me, xFilter) shouldBe true
        d.matches(d.putCardOnTopOfLibrary(me, phyrexian.name), me, xFilter) shouldBe false
    }

    test("the predicate reads a permanent on the battlefield too") {
        val d = driver(); val me = d.activePlayer!!
        d.matches(d.putPermanentOnBattlefield(me, phyrexian.name), me, phyrexianFilter) shouldBe true
        d.matches(d.putPermanentOnBattlefield(me, colored.name), me, phyrexianFilter) shouldBe false
    }

    test("description reads the Oracle symbol") {
        CardPredicate.HasManaSymbolInCost(ManaSymbolKind.PHYREXIAN).description shouldBe "with {H} in its mana cost"
        CardPredicate.HasManaSymbolInCost(ManaSymbolKind.X).description shouldBe "with {X} in its mana cost"
    }
})
