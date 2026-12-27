package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.Speed
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Rules rewritten for every player alike — Furnace of Rath's doubled damage, Root Maze's tapped
 * entries, Upwelling's kept mana — read as [IntentTag.SYMMETRIC_RULE], never as the one-sided
 * payoff ([IntentTag.DAMAGE_AMPLIFIER], [IntentTag.MANA_DENIAL]) the same effect type is when it
 * only hits the opponent. Gaea's Herald's "creature spells can't be countered" is the standing
 * shield over our spells Autumn's Veil grants for a turn. Unread, the two replacement-only
 * enchantments priced as a blank permanent and the statics as "abilities not recognised".
 */
class SymmetricRuleReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a symmetric damage doubler reads as a symmetric rule, not our amplifier") {
            for (name in listOf("Furnace of Rath", "Dictate of the Twin Gods")) {
                val intent = CardIntentAnalyzer.analyze(card(name))
                withClue(name) {
                    intent.tags shouldContain IntentTag.SYMMETRIC_RULE
                    intent.tags shouldNotContain IntentTag.DAMAGE_AMPLIFIER
                }
            }
            // Dictate has flash (instant speed); Furnace is a plain standing rule.
            CardIntentAnalyzer.analyze(card("Furnace of Rath")).speed shouldBe Speed.STATIC
        }

        test("Dense Canopy restricts both players' flyers while Cloud Sprite restricts only itself") {
            val canopy = CardIntentAnalyzer.analyzeInPlay(card("Dense Canopy"))
            canopy.tags shouldContain IntentTag.SYMMETRIC_RULE
            canopy.tags shouldNotContain IntentTag.COMBAT_RESTRICTION
            canopy.tags shouldNotContain IntentTag.EVASION_GRANT
            val prior = CardIntentAnalyzer.priorLadder(canopy).maxOf { it.value }
            (prior > 0.5 && prior < 2.0) shouldBe true

            val sprite = CardIntentAnalyzer.analyze(card("Cloud Sprite")).tags
            sprite shouldContain IntentTag.COMBAT_RESTRICTION
            sprite shouldNotContain IntentTag.SYMMETRIC_RULE
        }

        test("an entry tax over every player is a symmetric rule; over the opponents' lands it is mana denial") {
            val maze = CardIntentAnalyzer.analyze(card("Root Maze"))
            maze.tags shouldContain IntentTag.SYMMETRIC_RULE
            maze.tags shouldNotContain IntentTag.MANA_DENIAL
            maze.speed shouldBe Speed.STATIC
            val kismet = CardIntentAnalyzer.analyze(card("Kismet")).tags
            kismet shouldContain IntentTag.MANA_DENIAL
            kismet shouldNotContain IntentTag.SYMMETRIC_RULE
        }

        test("an upkeep cost handed to every creature or artifact is a symmetric rule, not removal") {
            for (name in listOf("Magus of the Tabernacle", "The Tabernacle at Pendrell Vale", "Energy Flux")) {
                val tags = CardIntentAnalyzer.analyze(card(name)).tags
                withClue(name) {
                    tags shouldContain IntentTag.SYMMETRIC_RULE
                    tags shouldNotContain IntentTag.REMOVAL
                }
            }
        }

        test("changing color words affects every player without recoloring permanents") {
            val intent = CardIntentAnalyzer.analyzeInPlay(card("Swirl the Mists"))
            intent.tags shouldContain IntentTag.SYMMETRIC_RULE
            intent.tags shouldNotContain IntentTag.RECOLOR
            val prior = CardIntentAnalyzer.priorLadder(intent).maxOf { it.value }
            (prior > 0.5 && prior < 2.0) shouldBe true
        }

        test("mana that never empties is a symmetric rule") {
            CardIntentAnalyzer.analyze(card("Upwelling")).tags shouldContain IntentTag.SYMMETRIC_RULE
        }

        test("creature spells that can't be countered shield our spells") {
            CardIntentAnalyzer.analyze(card("Gaea's Herald")).tags shouldContain IntentTag.PROTECTION
        }

        test("a symmetric rule prices above a blank permanent and stays modest") {
            val furnace = CardIntentAnalyzer.priorLadder(CardIntentAnalyzer.analyzeInPlay(card("Furnace of Rath")))
                .maxOf { it.value }
            withClue("Furnace prior") { (furnace > 0.5 && furnace < 2.0) shouldBe true }
        }
    }
}
