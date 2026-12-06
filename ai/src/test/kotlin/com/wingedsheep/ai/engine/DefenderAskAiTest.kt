package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardAsks
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.PrintedFilter
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * A card that lets defenders attack — the static "can attack as though it didn't have defender"
 * (Warmonger's Chariot) or the one-turn targeted lift (Assault Formation) — asks the deck for its
 * own creatures with defender, and an Aura carrying the static (Animate Wall) helps its host.
 */
class DefenderAskAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("Warmonger's Chariot asks for defenders, fed like a trigger since it lifts one host") {
            val chariot = card("Warmonger's Chariot")
            val asks = CardAsks.of(chariot)
            asks shouldHaveSize 1
            asks.single().wanted shouldBe DeckSynergy.FEEDERS_WANTED
            PrintedFilter.matches(card("Wall of Omens"), asks.single().filter) shouldBe true
            PrintedFilter.matches(card("Grizzly Bears"), asks.single().filter) shouldBe false
            SynergyAxes.of(chariot).isPayoff shouldBe true
        }

        test("Warmonger's Chariot's defender lift on its host is a combat enhancement") {
            CardIntentAnalyzer.analyze(card("Warmonger's Chariot")).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("Assault Formation's targeted lift asks for defenders") {
            val asks = CardAsks.of(card("Assault Formation"))
            asks shouldHaveSize 1
            PrintedFilter.matches(card("Wall of Omens"), asks.single().filter) shouldBe true
            PrintedFilter.matches(card("Grizzly Bears"), asks.single().filter) shouldBe false
        }

        test("Animate Wall helps the Wall it enchants") {
            TargetPolarityAnalyzer.forSpell(card("Animate Wall")) shouldBe listOf(TargetPolarity.BENEFICIAL)
            CardIntentAnalyzer.analyze(card("Animate Wall")).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("a defender that lifts its own defender doesn't ask for defenders") {
            // Spire Serpent still asks for the artifacts its metalcraft counts — just not for walls.
            CardAsks.of(card("Spire Serpent")).filter { PrintedFilter.matches(card("Wall of Omens"), it.filter) == true }
                .shouldBeEmpty()
        }
    }
}
