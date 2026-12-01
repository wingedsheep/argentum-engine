package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Search your graveyard and/or library for a card named Arachnus Web and put it onto the
 * battlefield attached to target creature" (Arachnus Spinner): the named Aura is a lock, so the
 * creature that wears it is the one hurt — the reading Arachnus Web gets when it is cast.
 * And "choose one — this creature becomes a 4/4 Rhino …, a 2/2 Bird …, or a 0/8 Plant"
 * (Skinshifter): every mode animates the source itself, which needs no intent, so the modal does not.
 *
 * Unread, the Spinner's creature slot was UNKNOWN and Skinshifter's ability had no intent.
 */
class NamedAuraTutorAttachAndSelfModalAnimationReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("the creature a tutored Arachnus Web is attached to is the one hurt") {
            val spinner = card("Arachnus Spinner")
            val ability = spinner.script.activatedAbilities.single()
            val lookup = { name: String -> cardRegistry.getCard(name) }
            TargetPolarityAnalyzer.forAbility(spinner, ability, lookup) shouldBe listOf(TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(spinner, lookup)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("a modal ability whose every mode animates the source needs no intent") {
            val reading = AiReadingAudit.read(card("Skinshifter"))
            withClue("$reading") { reading.readFully shouldBe true }
        }
    }
}
