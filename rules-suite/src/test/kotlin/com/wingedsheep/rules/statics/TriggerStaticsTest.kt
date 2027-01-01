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
        val entering = AdditionalETBOrLTBTriggers(creatures)
        val dying = AdditionalDeathTriggers(permanentsYouControl = Filter.Any)
        fun Section.itsOwn(words: String, doubler: StaticAbility, trigger: TriggerSpec, event: Game.(Obj) -> Unit) = rule("603.2d", words) {
            val it = you.controls(creature(2, 2) { countsEach(trigger) })
            you.controls(static(doubler))
            event(it)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        val entersOrDies = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        itsOwn("for the half of an \"or\" that happened: dying", dying, entersOrDies) { you.does(it) { t -> Effects.Destroy(t) } }
        itsOwn("for the half of an \"or\" that happened: attacking", AdditionalAttackTriggers(), Triggers.or(Triggers.self.enters(), Triggers.self.attacks())) { attack(it) }
        rule("603.2d", "for the half of an \"or\" that happened: entering, and not for the other half") {
            you.controls(static(entering))
            val it = you.resolves(creature(1, 1) { countsEach(entersOrDies) })
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
            you.does(it) { t -> Effects.Destroy(t) }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 3
        }
        rule("603.2d", "once for \"one or more\", however many entered") {
            you.controls(whenever(Triggers.oneOrMore(creatures).enter()))
            you.controls(static(entering))
            val two = List(2) { you.hasInGraveyard(creature(1, 1)) }
            you.does(two[0], two[1]) { a, b -> Effects.Composite(listOf(Effects.Move(a, Zone.BATTLEFIELD), Effects.Move(b, Zone.BATTLEFIELD))) }
            resolve()
            you.life shouldBe 22
        }
        rule("603.2d", "once for \"one or more\" leaving") {
            you.controls(whenever(Triggers.oneOrMore(creatures).leave()))
            you.controls(static(AdditionalETBOrLTBTriggers(creatures, directions = setOf(BattlefieldDirection.LEAVING))))
            repeat(2) { you.controls(creature(1, 1)) }
            you.does(Effects.DestroyAll(creatures))
            resolve()
            you.life shouldBe 22
        }
        rule("603.2d", "for creatures attacking you, whoever they belong to") {
            you.controls(whenever(Triggers.you.isAttacked()))
            you.controls(static(AdditionalAttackTriggers()))
            val two = List(2) { opponent.controls(creature(1, 1)) }
            advanceTo(Step.DECLARE_ATTACKERS, whose = opponent)
            attack(two[0], two[1])
            resolve()
            you.life shouldBe 22
        }
        rule("603.10a", "though the doubler leaves with what it doubles") {
            you.controls(whenever(Triggers.a(creatures).leaves()))
            you.controls(creature(1, 1) {
                staticAbility { ability = AdditionalETBOrLTBTriggers(creatures, directions = setOf(BattlefieldDirection.LEAVING)) }
            })
            you.does(Effects.DestroyAll(creatures))
            resolve()
            you.life shouldBe 22
        }
        rule("603.2d", "each time over: two doublers make three, of different kinds too") {
            you.controls(whenever(Triggers.a(creatures).enters()))
            you.controls(static(entering))
            you.controls(static(AdditionalSourceTriggers(Filter.Enchantment)))
            you.resolves(creature(1, 1))
            resolve()
            you.life shouldBe 23
        }
        rule("603.10a", "for its own death, when its ability triggers from the graveyard") {
            val it = you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.dies(); triggerZone = Zone.GRAVEYARD; effect = gainLife() }
            })
            you.controls(static(dying))
            you.does(it) { t -> Effects.Destroy(t) }
            resolve()
            you.life shouldBe 22
        }
        rule("603.2d", "but not for a delayed ability, though what made it is a permanent") {
            you.resolves(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.CreateGlobalTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.a(creatures).enters(); effect = gainLife() }, Duration.EndOfTurn)
                }
            })
            you.controls(static(entering))
            you.resolves(creature(1, 1))
            resolve()
            you.life shouldBe 21
        }
        rule("111.13", "but not for creating tokens, which is not their entering") {
            you.controls(whenever(Triggers.you.createOneOrMoreTokens()))
            you.controls(static(entering))
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            resolve()
            you.life shouldBe 21
        }
        rule("114.5", "but not for an emblem, which is no permanent") {
            you.resolves(instant { effect = Effects.CreateGlobalTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.a(creatures).enters(); effect = gainLife() }, emblem = true) })
            you.controls(static(entering))
            you.resolves(creature(1, 1))
            resolve()
            you.life shouldBe 21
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
