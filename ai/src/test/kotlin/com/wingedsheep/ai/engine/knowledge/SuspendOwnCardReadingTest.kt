package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.definitions.fut.cards.Delay
import com.wingedsheep.mtg.sets.definitions.fut.cards.Epochrasite
import com.wingedsheep.mtg.sets.definitions.fut.cards.JhoiraOfTheGhitu
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * Suspend handed to a card of our own — "when this creature dies, exile it with three time counters
 * on it and it gains suspend" (Epochrasite), "{2}, Exile a nonland card from your hand: put four time
 * counters on the exiled card … it gains suspend" (Jhoira of the Ghitu) — is a spell we cast later
 * without paying its mana cost: a free spell banked in exile. Suspend on the spell Delay counters is
 * the opponent's card given back, never a free spell of ours.
 */
class SuspendOwnCardReadingTest : FunSpec({

    test("Epochrasite suspending itself from the graveyard reads as a free spell") {
        val dies = Epochrasite.script.triggeredAbilities.single()
        CardIntentAnalyzer.analyzeEffect(dies.effect, dies.allTargetRequirements).tags shouldContain IntentTag.FREE_SPELL
    }

    test("Jhoira suspending the card its cost exiled reads as a free spell") {
        val ability = JhoiraOfTheGhitu.script.activatedAbilities.single()
        CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements).tags shouldContain IntentTag.FREE_SPELL
    }

    test("Delay suspending the spell it counters is no free spell of ours") {
        val spell = Delay.script.spellEffect!!
        CardIntentAnalyzer.analyzeEffect(spell, Delay.script.targetRequirements).tags shouldNotContain IntentTag.FREE_SPELL
    }
})
