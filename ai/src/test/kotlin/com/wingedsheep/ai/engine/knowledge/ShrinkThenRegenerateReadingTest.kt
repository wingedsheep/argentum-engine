package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Put a -1/-1 counter on target creature. Then if that creature's toughness is 1 or greater,
 * regenerate it" (Gore Vassal) is removal for an X/1 or a paid shield for our own creature:
 * the slot reads two-sided, so the simulation weighs both, instead of falling to unread.
 */
class ShrinkThenRegenerateReadingTest : FunSpec({
    val catalog by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }

    test("a -1/-1 counter followed by regeneration reads flexible") {
        val ability = (catalog["Gore Vassal"] ?: error("Gore Vassal is not in the card catalog"))
            .script.activatedAbilities.single()
        TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
            listOf(TargetPolarity.FLEXIBLE)
    }
})
