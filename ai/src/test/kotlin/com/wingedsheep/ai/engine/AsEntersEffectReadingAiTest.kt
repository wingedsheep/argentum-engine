package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Ixidron
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * An "as this permanent enters, …" replacement ([com.wingedsheep.sdk.scripting.OnEnterRun]) does
 * what an enters trigger would do, so the readers see its effect as one. Ixidron turning every other
 * nontoken creature face down neutralizes the opponent's board, and its draft heuristic pays for
 * that rather than pricing it as a bare body.
 */
class AsEntersEffectReadingAiTest : FunSpec({

    val bareBody = Ixidron.copy(script = Ixidron.script.copy(replacementEffects = emptyList()))

    test("an as-enters mass turn-face-down reads as neutralizing removal") {
        CardIntentAnalyzer.analyze(Ixidron).tags shouldContain IntentTag.NEUTRALIZE
    }

    test("the draft heuristic prices the as-enters effect above the same body without it") {
        LimitedCardRater.heuristicRate(Ixidron) shouldBeGreaterThan LimitedCardRater.heuristicRate(bareBody)
    }
})
