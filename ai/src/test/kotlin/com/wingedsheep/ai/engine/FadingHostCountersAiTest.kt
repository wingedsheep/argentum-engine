package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** An Aura that gives its host counters and takes them back one at a time (Shape of the Wiitigo) is a gift that fades. */
class FadingHostCountersAiTest : ScenarioTestBase() {
    init {
        test("Shape of the Wiitigo is a pump for its host, never removal") {
            val shape = cardRegistry.getCard("Shape of the Wiitigo")!!
            AiReadingAudit.read(shape).readFully shouldBe true
            TargetPolarityAnalyzer.forSpell(shape) shouldBe listOf(TargetPolarity.BENEFICIAL)
            val tags = CardIntentAnalyzer.analyze(shape).tags
            (IntentTag.PUMP in tags) shouldBe true
            (IntentTag.REMOVAL in tags) shouldBe false
            // Once it is in play its enter trigger is spent, but the fading is still no removal.
            (IntentTag.REMOVAL in CardIntentAnalyzer.analyzeInPlay(shape).tags) shouldBe false
        }

        test("an Aura that takes counters it never gave still hurts its host") {
            val drain = card("Fading Host Test Drain") {
                manaCost = "{G}"
                typeLine = "Enchantment — Aura"
                auraTarget = TargetObject(filter = TargetFilter.Creature)
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.UPKEEP)
                    effect = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedCreature)
                }
            }
            TargetPolarityAnalyzer.forSpell(drain) shouldBe listOf(TargetPolarity.HARMFUL)
            (IntentTag.REMOVAL in CardIntentAnalyzer.analyze(drain).tags) shouldBe true
        }

        test("the AI enchants its own creature, not the opponent's better one") {
            val result = PuzzleRunner(cardRegistry) { scenario() }.run(
                AiPuzzle(
                    id = "fading-host-counters", category = PuzzleCategory.NON_CREATURE_VALUATION,
                    expectation = "Six +1/+1 counters go on our own creature", aiSeat = 1,
                    position = { s ->
                        s.withPlayers().withTurnNumber(5)
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Craw Wurm")
                            .withCardInHand(1, "Shape of the Wiitigo")
                            .withLandsOnBattlefield(1, "Forest", 6)
                            .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest")
                            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
                    },
                    check = { shouldCast("Shape of the Wiitigo"); shouldTarget("Grizzly Bears") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
