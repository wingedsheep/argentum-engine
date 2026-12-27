package com.wingedsheep.rules.combat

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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** What cards say about goaded creatures, and about whom a creature attacks. */
class GoadVocabularyTest : RulesTest({
    section("Goaded creatures") {
        fact("are goaded until your next turn, and can be freed of it") {
            val bear = opponent.controls(creature(2, 2))
            opponent.controls(creature(3, 3))
            you.does(bear) { Effects.Goad(it) }
            matching(Filter.Creature.goaded()) shouldBe setOf(bear)
            you.does(bear) { Effects.RemoveGoad(it) }
            matching(Filter.Creature.goaded()) shouldBe emptySet()
        }
        fact("whenever a goaded creature attacks") {
            val bear = opponent.controls(creature(2, 2))
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature).attacks(setOf(AttackPredicate.Goaded))) })
            you.does(bear) { Effects.Goad(it) }
            advanceTo(Step.DECLARE_ATTACKERS, whose = opponent)
            attack(bear)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("combat damage by a creature that had to attack this combat") {
            val bear = opponent.controls(creature(2, 2))
            val volunteer = opponent.controls(creature(2, 2))
            you.controls(enchantment {
                countsEach(Triggers.a(Filter.Creature).dealsCombatDamage(Recipient.AnyPlayer, requires = setOf(DamagePredicate.SourceHadToAttackThisCombat)))
            })
            you.does(bear) { Effects.Goad(it) }
            advanceTo(Step.DECLARE_ATTACKERS, whose = opponent)
            attack(bear, volunteer)
            combatDamage()
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        for ((joins, times) in listOf(JoinAttackOf.Source to 1, JoinAttackOf.AnyMember to 2, JoinAttackOf.MemberWithSameController to 2)) {
            fact("combat damage by a creature that had to join another attacker: $joins") {
                val leader = you.controls(creature(2, 2) {
                    staticAbility { ability = MustAttack(Group.AllCreaturesYouControl, joins = joins) }
                })
                val follower = you.controls(creature(2, 2))
                you.controls(enchantment {
                    countsEach(Triggers.a(Filter.Creature).dealsCombatDamage(Recipient.AnyPlayer, requires = setOf(DamagePredicate.SourceHadToAttackThisCombat)))
                })
                attack(leader, follower)
                combatDamage()
                resolve()
                you.counters(CounterType.ENERGY) shouldBe times
            }
        }
        rule("701.15a", "by two players, until each of their next turns", players = 3) {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.Goad(it) }
            thirdPlayer.does(bear) { Effects.Goad(it) }
            advanceTo(Step.DECLARE_ATTACKERS, whose = opponent)
            illegal { attack() }
            attack(bear, defender = you)
            advanceTo(Step.UPKEEP, whose = thirdPlayer)
            matching(Filter.Creature.goaded()) shouldBe setOf(bear)
            advanceTo(Step.UPKEEP, whose = you)
            matching(Filter.Creature.goaded()) shouldBe emptySet()
        }
    }

    section("Whom it attacks") {
        fact("an opponent or a planeswalker they control") {
            val walker = opponent.controls(planeswalker(3))
            val (first, second, home) = List(3) { you.controls(creature(1, 1)) }
            advanceTo(Step.DECLARE_ATTACKERS)
            attackEach(first to opponent, second to walker)
            matching(Filter.Creature.attackingAnOpponentOrTheirPlaneswalkers()) shouldBe setOf(first, second)
            home.isTapped shouldBe false
        }
        fact("a player, or that player or a permanent they control") {
            val walker = opponent.controls(planeswalker(3))
            val (first, second) = List(2) { you.controls(creature(1, 1)) }
            advanceTo(Step.DECLARE_ATTACKERS)
            attackEach(first to opponent, second to walker)
            matching(Filter.Creature.attackingPlayer(EffectTarget.Controller), by = opponent) shouldBe setOf(first)
            matching(Filter.Creature.attackingPlayer(EffectTarget.Controller, orTheirPermanents = true), by = opponent) shouldBe setOf(first, second)
        }
        fact("alone, on either side") {
            val attacker = you.controls(creature(3, 3))
            val blocker = opponent.controls(creature(1, 1))
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature.withStatePredicate(StatePredicate.AttackingOrBlockingAlone)).dies()) })
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }
})
