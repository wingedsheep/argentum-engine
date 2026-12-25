package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Sacrifice a creature: Add {R}" (Thermopod) kills our creatures as any other outlet does: the
 * mana ability's cost is read, so the deckbuilder pairs it with "whenever a creature dies" payoffs.
 */
class ManaSacrificeOutletReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("a creature-sacrificing mana ability is an outlet that feeds deaths") {
        SynergyAxes.of(card("Thermopod")).feeds shouldContain SynergyAxis.DEATH
        CardIntentAnalyzer.analyze(card("Thermopod")).tags shouldContain IntentTag.SACRIFICE_OUTLET
    }

    test("a Food-eating mana ability is no outlet: a Food never dies") {
        SynergyAxes.of(card("Gilded Goose")).feeds shouldNotContain SynergyAxis.DEATH
        CardIntentAnalyzer.analyze(card("Gilded Goose")).tags shouldNotContain IntentTag.SACRIFICE_OUTLET
    }

    test("a plain mana ability is neither") {
        SynergyAxes.of(card("Boreal Druid")).feeds shouldNotContain SynergyAxis.DEATH
        CardIntentAnalyzer.analyze(card("Boreal Druid")).tags shouldNotContain IntentTag.SACRIFICE_OUTLET
    }
})
