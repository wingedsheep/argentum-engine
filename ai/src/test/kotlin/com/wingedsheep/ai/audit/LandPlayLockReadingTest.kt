package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Target player can't play lands this turn" (`PreventLandPlaysThisTurnEffect` — Turf Wound,
 * Moonhold) is a land drop denied: the player slot is aimed at an opponent, and the card reads as
 * [IntentTag.MANA_DENIAL], as Ward of Bones's opponents-only `PlayersCantPlayLands` does. Rock
 * Jockey's "you can't play lands this turn" binds its own controller: a price, not denial.
 * Unread, Turf Wound's slot was "can't tell if this helps or hurts" and Rock Jockey's trigger had
 * no intent.
 */
class LandPlayLockReadingTest : FunSpec({

    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("a land lock on target player aims the slot at an opponent and reads as mana denial") {
        listOf("Turf Wound", "Moonhold").forEach { name ->
            withClue(name) {
                val c = card(name)
                AiReadingAudit.read(c).readFully shouldBe true
                TargetPolarityAnalyzer.forSpell(c) shouldBe listOf(TargetPolarity.HARMFUL)
                CardIntentAnalyzer.analyze(c).tags shouldContain IntentTag.MANA_DENIAL
            }
        }
    }

    test("an opponents-only static land lock reads as mana denial") {
        CardIntentAnalyzer.analyze(card("Ward of Bones")).tags shouldContain IntentTag.MANA_DENIAL
    }

    test("a land lock on its own controller is a price, not mana denial") {
        val jockey = card("Rock Jockey")
        AiReadingAudit.read(jockey).readFully shouldBe true
        CardIntentAnalyzer.analyze(jockey).tags shouldNotContain IntentTag.MANA_DENIAL
        CardIntentAnalyzer.analyze(card("Worms of the Earth")).tags shouldNotContain IntentTag.MANA_DENIAL
    }

    test("a filtered land lock (lands from graveyards only) is not mana denial") {
        CardIntentAnalyzer.analyze(card("Tomik, Distinguished Advokist")).tags shouldNotContain IntentTag.MANA_DENIAL
    }
})
