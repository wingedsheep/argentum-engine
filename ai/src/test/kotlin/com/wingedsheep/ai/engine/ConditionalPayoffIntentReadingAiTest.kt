package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class ConditionalPayoffIntentReadingAiTest : ScenarioTestBase() {
    private fun definition(name: String) = cardRegistry.getCard(name) ?: error("Missing $name")

    private fun spellTags(name: String) = definition(name).let {
        CardIntentAnalyzer.analyzeEffect(it.script.spellEffect!!, it.script.targetRequirements, source = it).tags
    }

    private fun activationTags(name: String) = definition(name).let { source ->
        val ability = source.script.activatedAbilities.single()
        CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements, source = source).tags
    }

    init {
        test("a permanent flipping itself needs no independent target or timing intent") {
            val reading = AiReadingAudit.read(definition("Sasaya, Orochi Ascendant"))
            reading.abilities.flatMap { it.findings }.single { it.check == AiReadingAudit.Check.INTENT }.read shouldBe true
        }

        test("the active player's selected untap is an exception to a lock") {
            val source = definition("Hokori, Dust Drinker")
            val trigger = source.script.triggeredAbilities.single()
            CardIntentAnalyzer.analyzeEffect(trigger.effect, source = source).tags shouldContain IntentTag.UNTAP_LOCK
        }

        test("untapping a subset of both sides' lands and creatures refreshes both boards") {
            val tags = activationTags("Patron of the Orochi")
            tags shouldContain IntentTag.SYMMETRIC_RULE
            tags shouldNotContain IntentTag.RAMP
        }

        test("a counter that grants its bearer indestructible protects our chosen permanent") {
            activationTags("That Which Was Taken") shouldContain IntentTag.PROTECTION
        }

        test("returning the cards a delayed trigger captured from the graveyard recovers them") {
            spellTags("Pure Intentions") shouldContain IntentTag.RECURSION
        }

        test("doubling damage only from a chosen source amplifies our damage") {
            spellTags("Overblaze") shouldContain IntentTag.DAMAGE_AMPLIFIER
        }

        test("making the opponent lose life or sacrifice their permanents offers both payoffs") {
            spellTags("Choice of Damnations") shouldContainAll listOf(IntentTag.DAMAGE_TO_PLAYERS, IntentTag.REMOVAL)
        }
    }
}
