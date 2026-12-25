package com.wingedsheep.ai.engine

import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * A creature that sacrifices itself at the end step attacks once and never blocks, so the draft
 * heuristic must not price its body as one that stays.
 */
class FleetingBodyRatingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")
    fun terms(name: String) = LimitedCardRater.explain(card(name)).heuristic.map { it.part }

    test("an unconditional end-step sacrifice is discounted") {
        terms("Lightning Serpent") shouldContain "Fleeting body"
        LimitedCardRater.heuristicRate(card("Lightning Serpent")) shouldBeLessThan 3.5
    }

    test("a sacrifice the kicker turns off is not") {
        terms("Skizzik") shouldNotContain "Fleeting body"
    }
})
