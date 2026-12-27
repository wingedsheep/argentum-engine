package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "The next time damage would be dealt to target creature this turn, destroy that creature instead"
 * (Kill-Suit Cultist) is aimed at a creature we want gone and reads as removal; the same replacement
 * with another result says nothing of the kind.
 */
class NextDamageReplacementReadingTest : FunSpec({

    fun spell(name: String, instead: Effect) = card(name) {
        manaCost = "{B}"
        typeLine = "Instant"
        spell { effect = Effects.ReplaceNextDamage(target(TargetFilter.Creature), instead) }
    }

    test("destroying what would be damaged is removal aimed at an opponent's creature") {
        val doom = spell("Next Damage Destroys", Effects.Destroy(EffectTarget.TriggeringEntity))
        AiReadingAudit.read(doom).readFully shouldBe true
        TargetPolarityAnalyzer.forSpell(doom) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(doom).tags shouldContain IntentTag.REMOVAL
    }

    test("gaining life instead of the damage is not") {
        CardIntentAnalyzer.analyze(spell("Next Damage Gains Life", Effects.GainLife(1))).tags shouldNotContain IntentTag.REMOVAL
    }
})
