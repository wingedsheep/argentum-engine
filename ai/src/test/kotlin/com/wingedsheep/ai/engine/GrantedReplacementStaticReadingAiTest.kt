package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A lord that hands its group a replacement effect — [GrantReplacementEffect], "Creatures you
 * control have 'Prevent all damage that would be dealt to this creature'" — reads as the same
 * replacement printed on each holder does: a damage shield, [IntentTag.PROTECTION].
 */
class GrantedReplacementStaticReadingAiTest : FunSpec({
    val banner = card("Test Warding Banner") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility {
            ability = GrantReplacementEffect(
                PreventDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self)),
                GroupFilter(GameObjectFilter.Creature.youControl()),
            )
        }
    }

    test("a granted damage shield reads as protection") {
        CardIntentAnalyzer.staticTags(banner.script.staticAbilities.single()) shouldContain IntentTag.PROTECTION
        val reading = AiReadingAudit.read(banner)
        withClue("$reading") { reading.readFully shouldBe true }
    }
})
