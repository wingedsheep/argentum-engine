package com.wingedsheep.rules.triggers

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

/** Events that look like what a narrowed trigger waits for, but fall outside its limit: nothing triggers (CR 603.2). */
class TriggerLimitsTest : RulesTest({

    section("What its target may be") {
        fact("another card in the graveyard than itself") {
            val ghoul = you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.Move(target(TargetFilter.CreatureInYourGraveyard.other()), Zone.HAND) }
            })
            you.does(ghoul) { Effects.Destroy(it) }
            (ghoul.inGraveyard to decision) shouldBe (true to null)
        }
        rule("603.3d", "another card in the graveyard than the one that caused it") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Creature.youControl()).dies()
                    effect = Effects.Move(target(TargetFilter.CreatureInYourGraveyard.otherThanTriggeringEntity()), Zone.HAND)
                }
            })
            val (first, second) = List(2) { you.controls(creature(1, 1)) }
            you.does(first) { Effects.Destroy(it) }
            (first.inGraveyard to decision) shouldBe (true to null)
            you.does(second) { Effects.Destroy(it) }
            if (decision is ChooseTargetsDecision) { chooseTargets(first); resolve() }
            (first.zone to second.zone) shouldBe (Zone.HAND to Zone.GRAVEYARD)
        }
    }
    val creatures = Filter.Creature
    val mine = creatures.youControl()
    val bear = creature(2, 2)
    fun RulesTest.Section.ignores(words: String, trigger: TriggerSpec, event: Game.() -> Unit) = fires(words, trigger, times = 0, event = event)

    section("Stays quiet") {
        ignores("a chapter before a Saga's final one", Triggers.you.sagaChapterResolves(finalOnly = true)) {
            you.resolves(permanent("Enchantment — Saga") { (1..2).forEach { sagaChapter(it) { effect = gainLife() } } })
        }
        ignores("a creature spell targeted, for \"a creature becomes the target\"", Triggers.a(mine).becomesTarget(byOpponent = true)) {
            opponent.resolves(counterSpell, you.casts(bear))
        }
        ignores("a creature sacrificed, but not to emerge", Triggers.a(mine).leaves(to = Zone.GRAVEYARD, asEmergeSacrifice = true)) {
            you.does(you.controls(bear)) { Effects.SacrificeTarget(it) }
        }
        itself("a counter removed, but not to prevent damage", Triggers.self.losesCounters(byDamagePrevention = true), times = 0) { bear ->
            bear.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.does(bear) { Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
        }
        ignores("a battle dealt combat damage, for \"to a player\"", Triggers.oneOrMore(mine).dealCombatDamageToAPlayer()) {
            val siege = you.casts(permanent("Battle — Siege") { startingDefense = 3 })
            resolveTop()
            if (decision != null) chooseOption(0)
            attack(you.controls(bear), defender = siege)
            combatDamage()
        }
        ignores("counters its controller didn't put there", Triggers.a(creatures).getsCounters(by = Player.ControllerOfTriggeringEntity)) {
            opponent.does(you.controls(bear)) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
        }
        fact("its own evolving, for \"another\"") {
            you.controls(creature(2, 2) { evolve(); countsEach(Triggers.another().evolves()) })
            you.resolves(creature(3, 3))
            you.counters(CounterType.ENERGY) shouldBe 0
            you.controls(creature(1, 1) { evolve() })
            you.resolves(creature(2, 2))
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }
})
