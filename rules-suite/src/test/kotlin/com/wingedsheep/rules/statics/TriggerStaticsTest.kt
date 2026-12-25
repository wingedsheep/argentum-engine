package com.wingedsheep.rules.statics

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import com.wingedsheep.sdk.core.TurnPart

/** Static abilities that make triggers fire more or less often. */
class TriggerStaticsTest : RulesTest({

    val creatures = Filter.Creature
    fun whenever(trigger: TriggerSpec) = enchantment { triggeredAbility { this.trigger = trigger; effect = gainLife() } }

    section("An additional time") {
        /** With [doubler] out, [event] makes [trigger] gain 2 life instead of 1. */
        fun Section.doubles(words: String, doubler: StaticAbility, trigger: TriggerSpec, event: Game.() -> Unit) = rule("603.2d", words) {
            you.controls(whenever(trigger))
            you.controls(static(doubler))
            event()
            resolve()
            you.life shouldBe 22
        }
        doubles("for a creature entering", AdditionalETBOrLTBTriggers(creatures), Triggers.a(creatures).enters()) { you.resolves(creature(1, 1)) }
        doubles("for a creature dying", AdditionalDeathTriggers(permanentsYouControl = Filter.Any), Triggers.a(creatures).dies()) {
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.Destroy(it) }
        }
        doubles("for a creature attacking", AdditionalAttackTriggers(), Triggers.a(creatures).attacks()) { attack(you.controls(creature(1, 1))) }
        doubles("for casting an instant", AdditionalCastOrCopyTriggers(), Triggers.you.casts(Filter.Instant)) { you.casts(spell(Effects.DrawCards(1))) }
        doubles("for another permanent's ability", AdditionalSourceTriggers(Filter.Enchantment), Triggers.you.casts(Filter.Instant)) {
            you.casts(spell(Effects.DrawCards(1)))
        }
        rule("603.2d", "for gaining life") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.DrawCards(1) } })
            you.controls(static(AdditionalLifeGainTriggers))
            you.does(gainLife())
            resolve()
            you.hand.size shouldBe 2
        }
        fact("for a creature turned face up, and nothing else") {
            you.controls(whenever(Triggers.a().turnedFaceUp()))
            you.controls(whenever(Triggers.a(creatures).enters()))
            you.controls(static(AdditionalSourceTriggers(Filter.Permanent, excludeSelf = false, cause = AbilityTriggerCause.TURNED_FACE_UP)))
            val morph = you.resolves(creature(5, 5, cost = "{5}") { morph = "{0}" }, paying = "{3}", with = { copy(castFaceDown = true) })
            you.life shouldBe 21
            you.takes { TurnFaceUp(it, morph.id) }
            resolve()
            you.life shouldBe 23
        }
    }

    section("Not at all") {
        fact("creatures entering don't cause abilities to trigger") {
            you.controls(whenever(Triggers.a(creatures).enters()))
            opponent.controls(static(SuppressZoneChangeTriggers()))
            you.resolves(creature(1, 1))
            you.life shouldBe 20
        }
    }
})
