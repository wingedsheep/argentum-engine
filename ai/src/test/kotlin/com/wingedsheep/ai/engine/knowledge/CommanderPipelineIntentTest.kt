package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.engine.LimitedCardRater
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

class CommanderPipelineIntentTest : ScenarioTestBase() {
    private fun tags(name: String, index: Int = 0): Set<IntentTag> {
        val card = cardRegistry.requireCard(name)
        val slot = EffectWalker.slots(card.script)[index]
        return CardIntentAnalyzer.analyzeEffect(slot.effect, slot.targets, turnAhead = slot.turnAhead, source = card).tags
    }

    init {
        test("the vote picks which permanents to exile or which graveyard cards to recover") {
            val judgment = cardRegistry.requireCard("Council's Judgment")
            val spell = EffectWalker.slots(judgment.script).single()
            val removal = tags(judgment.name)
            removal shouldContain IntentTag.EXILE_REMOVAL
            removal shouldContain IntentTag.REMOVAL
            removal shouldNotContain IntentTag.SWEEPER
            LimitedCardRater.slotValue(spell, judgment) shouldBeGreaterThan 0.0
            tags("Custodi Squire") shouldContain IntentTag.RECURSION
            tags("Trial of a Time Lord", 3) shouldContain IntentTag.REMOVAL
        }

        test("taking a permanent from another player's library earns a card for us") {
            for (name in listOf("Curse of Unbinding", "Jhoira, Weatherlight Corsair", "Gift of Perfection", "The Borg Queen")) {
                withClue(name) { tags(name) shouldContain IntentTag.DRAW }
            }
            tags("Lonis, Cryptozoologist", 1) shouldContain IntentTag.DRAW
            tags("Arvinox, the Mind Flail") shouldContain IntentTag.DRAW
        }

        test("paid recasts and returns from exile or a graveyard recover cards") {
            for (name in listOf(
                "Danse Macabre", "Rejoin the Fight", "Hildibrand Manderville",
                "Oskar, Rubbish Reclaimer", "Triumph of Saint Katherine",
            )) withClue(name) { tags(name) shouldContain IntentTag.RECURSION }
            tags("Syrix, Carrier of the Flame", 1) shouldContain IntentTag.RECURSION
            tags("Coin of Fate", 1) shouldContain IntentTag.RECURSION
            tags("Livio, Oathsworn Sentinel", 1) shouldContain IntentTag.RECURSION
            tags("Oskar, Rubbish Reclaimer") shouldNotContain IntentTag.FREE_SPELL
        }

        test("the duration of a play permission determines how long it remains useful") {
            val trigger = cardRegistry.requireCard("Advanced Reconstruction").script.triggeredAbilities.first()
            CardIntentAnalyzer.analyzeEffect(trigger.effect).tags shouldContain IntentTag.IMPULSE
            tags("Advanced Reconstruction") shouldContain IntentTag.DRAW
            tags("Massimo, the Magician") shouldContain IntentTag.FREE_SPELL
        }

        test("exchanging entrants and returning a stolen creature have distinct payoffs") {
            val mirror = tags("Mirror of Life Trapping")
            mirror shouldContain IntentTag.SYMMETRIC_RULE
            mirror shouldNotContain IntentTag.EXILE_REMOVAL
            tags("The Best of Both Worlds", 2) shouldContain IntentTag.CONTROL_TRANSFER
        }

        test("an upkeep or end-step discard can hit the active player's hand") {
            tags("Curse of Obsession", 1) shouldContain IntentTag.DISCARD
            tags("Necrogoyf") shouldContain IntentTag.DISCARD
        }
    }
}
