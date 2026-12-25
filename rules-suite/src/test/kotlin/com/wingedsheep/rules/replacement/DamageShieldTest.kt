package com.wingedsheep.rules.replacement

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
/** Prevention and redirection effects that wait for damage: how much each takes, and when it is used up. */
class DamageShieldTest : RulesTest({

    val you1 = EffectTarget.Controller
    val anyChosen = PreventionSourceFilter.Chosen()

    /**
     * You make [shield] while an opponent's 3/3 is about to deal its damage to you, once by an
     * ability and once in combat. Then you are at [life], your wall has [wall] damage and the opponent is at [theirs].
     */
    fun Section.against3(words: String, life: Int, wall: Int = 0, theirs: Int = 20, unpreventable: Boolean = false, shield: (EffectTarget) -> Effect) {
        for (combat in listOf(false, true)) fact(if (combat) "$words, in combat" else words) {
            val guard = you.controls(creature(0, 9))
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            if (unpreventable) opponent.does(Effects.DamageCantBePreventedThisTurn())
            you.casts(targeting(TargetFilter.Creature) { shield(it) }, guard)
            resolve()
            if (decision is SelectCardsDecision) choose(attacker)
            if (combat) {
                attack(attacker)
                combatDamage()
            } else {
                opponent.does(attacker, you) { a, p -> Effects.DealDamage(3, p, damageSource = a) }
            }
            resolve()
            listOf(you.life, guard.damage, opponent.life) shouldBe listOf(life, wall, theirs)
        }
    }

    section("Preventing 3 damage to you") {
        against3("the next 2", life = 19) { Effects.PreventNextDamage(2, you1) }
        against3("the next 5", life = 20) { Effects.PreventNextDamage(5, you1) }
        against3("all of it", life = 20) { Effects.PreventDamage() }
        against3("all but 1, from a source you choose", life = 19) { Effects.PreventNextDamageLeavingAmount(Amount.Fixed(1)) }
        against3("half of it, rounded down", life = 18) { Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true, halve = true) }
        against3("all of it, from a source you choose", life = 20) { Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true) }
        against3("the next 2, from a source you choose", life = 19) { Effects.PreventDamage(sources = anyChosen, amount = Amount.Fixed(2)) }
        against3("all of it, from creatures", life = 20) {
            Effects.PreventDamage(sources = PreventionSourceFilter.Matching(Filter.Creature), alsoToYou = true)
        }
        against3("the next 2 to you and what you control", life = 19) {
            Effects.PreventDamage(toGroup = Filter.Permanent.youControl(), alsoToYou = true, amount = Amount.Fixed(2))
        }
        against3("all of it, gaining that much life", life = 23) {
            Effects.PreventDamage(direction = PreventionDirection.FromTarget, sources = PreventionSourceFilter.Matching(Filter.Creature), gainLifeFromPrevented = true)
        }
        against3("all of it, dealing that much to its controller", life = 20, theirs = 17) {
            Effects.PreventDamage(sources = anyChosen, onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), EffectTarget.ControllerOfTriggeringEntity))
        }
        against3("the next 2 to you or what you control from a source you choose, dealing that much elsewhere", life = 19, wall = 2) {
            Effects.PreventDamage(sources = anyChosen, amount = Amount.Fixed(2), toGroup = Filter.Permanent.youControl(), alsoToYou = true,
                onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), it))
        }
        against3("the next 2 to you or what you control, gaining that much life", life = 21) {
            Effects.PreventDamage(amount = Amount.Fixed(2), toGroup = Filter.Permanent.youControl(), alsoToYou = true, gainLifeFromPrevented = true)
        }
        rule("603.3d", "the next 5, divided as a triggered ability goes on the stack") {
            val (one, two) = you.controls(creature(0, 9)) to you.controls(creature(0, 9))
            you.casts(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    target = TargetObject(count = 5, minCount = 0, filter = TargetFilter.Creature)
                    effect = Effects.PreventDamage(amount = Amount.Fixed(5), dividedAmongTargets = true)
                }
            })
            resolveTop()
            chooseTargets(one, two)
            distribute(one to 1, two to 4)
            resolve()
            for (wall in listOf(one, two)) opponent.resolves(damageSpell(4), wall)
            (one.damage to two.damage) shouldBe (3 to 0)
        }
        against3("none of it, as it can't be prevented", life = 17, unpreventable = true) { Effects.PreventDamage() }
    }

    section("Redirecting 3 damage to you") {
        against3("to a creature", life = 20, wall = 3) { Effects.RedirectNextDamage(listOf(you1), redirectTo = it) }
        against3("2 of it", life = 19, wall = 2) { Effects.RedirectNextDamage(listOf(you1), redirectTo = it, amount = Amount.Fixed(2)) }
        against3("from a source you choose", life = 20, wall = 3) { Effects.RedirectDamageFromChosenSource(you1, it) }
        against3("back to its controller", life = 20, theirs = 17) { Effects.RedirectDamageFromChosenSource(you1, null) }
        against3("though it can't be prevented", life = 20, wall = 3, unpreventable = true) { Effects.RedirectNextDamage(listOf(you1), redirectTo = it) }
        rule("614.9", "not to something that is no longer a creature, or no longer there") {
            for (gone in listOf(true, false)) {
                val before = you.life
                val relic = you.controls(artifact())
                you.does(relic) { Effects.BecomeCreature(it, 2, 9) }
                you.does(relic) { Effects.RedirectNextDamage(listOf(you1), redirectTo = it) }
                if (gone) you.does(relic) { Effects.Exile(it) } else advanceToNextTurn()
                opponent.resolves(damageSpell(3), you)
                before - you.life shouldBe 3
            }
        }
        fact("the next time, whichever opponent it would be dealt to", players = 3) {
            val wall = opponent.controls(creature(0, 9))
            val shooter = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val t = target(TargetFilter.Creature)
                    effect = Effects.RedirectNextDamage(listOf(EffectTarget.PlayerRef(Player.EachOpponent)), redirectTo = t, fromSource = EffectTarget.Self)
                }
                activatedAbility { cost = Costs.Free; val t = target(Targets.Any); effect = Effects.DealDamage(1, t) }
            })
            you.activates(shooter, wall)
            resolve()
            for (player in listOf(thirdPlayer, opponent)) { you.activates(shooter, player, index = 1); resolve() }
            listOf(wall.damage, thirdPlayer.life, opponent.life) shouldBe listOf(1, 20, 19)
        }
        rule("614.5", "each effect once, however they point at each other") {
            val (left, right) = you.controls(creature(0, 9)) to you.controls(creature(0, 9))
            for (it in listOf(left, right)) {
                you.does(it) { Effects.RedirectNextDamage(emptyList(), it, scope = RedirectScope.CONTINUOUS, protectedFilter = Filter.Creature.youControl()) }
            }
            opponent.resolves(damageSpell(2), left)
            left.damage + right.damage shouldBe 2
        }
    }

    section("What it meets where it goes") {
        fact("prevention there, protection there, and other changes to it") {
            val (safe, tough) = you.controls(creature(0, 9)) to you.controls(creature(0, 9) { replacementEffect(SetDamageAmount(1, appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self))) })
            val warded = you.controls(creature(0, 9) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            you.does(safe) { Effects.PreventDamage(it) }
            for (wall in listOf(safe, tough, warded)) {
                you.casts(targeting(TargetFilter.Creature) { Effects.RedirectNextDamage(listOf(you1), redirectTo = it) }, wall)
                resolve()
                opponent.casts(instant("{R}") { val t = target(Targets.Any); effect = Effects.DealDamage(2, t) }, you, paying = "{R}")
                resolve()
            }
            listOf(you.life, safe.damage, tough.damage, warded.damage) shouldBe listOf(20, 0, 1, 0)
        }
    }

    section("A source of your choice") {
        val shooter = creature(1, 1, cost = "{1}") { activatedAbility { cost = Costs.Free; val t = target(Targets.Any); effect = Effects.DealDamage(1, t) } }
        rule("609.7a", "a permanent spell, and then the permanent it becomes") {
            for (shield in listOf(
                Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true),
                Effects.PreventDamage(sources = anyChosen),
                Effects.PreventDamage(sources = anyChosen, amount = Amount.Fixed(1)),
            )) {
                val spell = you.casts(shooter, paying = "{1}")
                opponent.casts(spell(shield))
                resolveTop()
                choose(spell)
                resolve()
                you.activates(spell, opponent)
                resolve()
            }
            opponent.life shouldBe 20
        }
        rule("609.7a", "one that has left, while its ability is on the stack") {
            val bomb = artifact { activatedAbility { cost = Costs.SacrificeSelf; val t = target(Targets.Any); effect = Effects.DealDamage(3, t) } }
            for (shield in listOf(Effects.RedirectDamageFromChosenSource(you1, null), Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true))) {
                val bomb = opponent.controls(bomb)
                opponent.activates(bomb, you)
                you.casts(spell(shield))
                resolveTop()
                chooseOption("${bomb.name} — departed source")
                resolve()
            }
            (you.life to opponent.life) shouldBe (20 to 17)
        }
        rule("609.7b", "only while it is still of the kind chosen") {
            val bear = opponent.controls(creature(2, 2, cost = "{G}"))
            you.casts(spell(Effects.PreventDamage(sources = PreventionSourceFilter.Chosen(Filter.Any.withColor(Color.GREEN)), nextInstanceOnly = true)))
            resolve()
            choose(bear)
            opponent.does(bear) { Effects.ChangeColor(it, setOf(Color.RED)) }
            opponent.does(bear, you) { b, p -> Effects.DealDamage(2, p, damageSource = b) }
            you.life shouldBe 18
        }
    }

    section("What uses it up") {
        rule("609.7b", "the next damage a chosen source deals to anything, while it is of the kind chosen") {
            val next = spell(Effects.PreventDamage(
                direction = PreventionDirection.FromTarget,
                sources = PreventionSourceFilter.Chosen(Filter.Any.withColor(Color.GREEN)),
                nextInstanceOnly = true
            ))
            val bear = opponent.controls(creature(2, 2, cost = "{G}"))
            val wall = you.controls(creature(0, 9))
            fun shielded() {
                you.casts(next)
                resolve()
                choose(bear)
            }
            fun bites(it: com.wingedsheep.rules.support.Target) = opponent.does(bear, it) { b, t -> Effects.DealDamage(2, t, damageSource = b) }
            shielded()
            bites(wall)
            wall.damage shouldBe 0
            bites(wall)
            wall.damage shouldBe 2
            shielded()
            opponent.does(bear) { Effects.ChangeColor(it, setOf(Color.RED)) }
            bites(you)
            you.life shouldBe 18
        }
        fact("only damage from the chosen source, to what it protects") {
            val (chosen, other) = opponent.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            val wall = you.controls(creature(0, 9))
            you.casts(spell(Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true)))
            resolve()
            choose(chosen)
            fun hit(source: Obj, victim: com.wingedsheep.rules.support.Target) = opponent.does(source, victim) { a, p -> Effects.DealDamage(1, p, damageSource = a) }
            hit(other, you)
            hit(chosen, wall)
            you.life shouldBe 19
            hit(chosen, you)
            you.life shouldBe 19
            hit(chosen, you)
            you.life shouldBe 18
        }
        rule("400.7", "not the same card come back as a new object") {
            val chosen = opponent.controls(creature(1, 1))
            you.casts(spell(Effects.PreventDamage(sources = anyChosen, nextInstanceOnly = true)))
            resolve()
            choose(chosen)
            opponent.does(chosen) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            opponent.does(chosen, you) { a, p -> Effects.DealDamage(1, p, damageSource = a) }
            you.life shouldBe 19
        }
        fact("not noncombat damage, if it's for combat damage") {
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.casts(spell(Effects.PreventNextDamageLeavingAmount(Amount.Fixed(1), combatOnly = true)))
            resolve()
            choose(attacker)
            opponent.does(attacker, you) { a, p -> Effects.DealDamage(2, p, damageSource = a) }
            you.life shouldBe 18
            attack(attacker)
            combatDamage()
            you.life shouldBe 17
        }
    }

    section("Removing a counter for each 1 prevented") {
        val hedgehog = creature(0, 9) { replacementEffect(PreventDamagePerCounter(CounterType.CHARGE)) }
        fact("as far as they go") {
            val it = you.controls(hedgehog).withCounters(CounterType.CHARGE, 3)
            opponent.resolves(damageSpell(5), it)
            (it.damage to it.counters(CounterType.CHARGE)) shouldBe (2 to 0)
        }
        rule("615.12", "even if none can be prevented") {
            val it = you.controls(hedgehog).withCounters(CounterType.CHARGE, 3)
            opponent.does(it) { Effects.DealDamage(4, it, cantBePrevented = true) }
            (it.damage to it.counters(CounterType.CHARGE)) shouldBe (4 to 0)
        }
        fact("not once it has lost the ability") {
            val it = you.controls(hedgehog).withCounters(CounterType.CHARGE, 3)
            you.does(it) { Effects.RemoveAllAbilities(it) }
            opponent.resolves(damageSpell(2), it)
            (it.damage to it.counters(CounterType.CHARGE)) shouldBe (2 to 3)
        }
    }
})
