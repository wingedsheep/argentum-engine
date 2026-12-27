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
        against3("a calculated amount from the chosen source", life = 19, wall = 2) {
            Effects.RedirectDamageFromChosenSource(you1, it, amount = Amount.Fixed(2))
        }
        fact("redirect to the controller of the next matching spell, even one cast later", players = 3) {
            val source = opponent.controls(creature(1, 1))
            you.does(Effects.RedirectNextDamage(
                protectedTargets = listOf(you1),
                redirectTo = EffectTarget.ControllerOfDamageSource,
                sourceFilter = Filter.InstantOrSorcery.currentlyIn(Zone.STACK)
            ))
            opponent.does(source, you) { a, p -> Effects.DealDamage(2, p, damageSource = a) }
            you.life shouldBe 18
            opponent.resolves(damageSpell(3), you)
            opponent.life shouldBe 17
            you.life shouldBe 18
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 17
        }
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
        fact("a fixed shield cannot follow its protected creature through a zone change") {
            val wall = you.controls(creature(0, 5))
            you.does(wall, opponent) { protectedTarget, recipient ->
                Effects.RedirectNextDamage(listOf(protectedTarget), recipient, amount = 2)
            }
            you.does(wall) { Effects.ReturnToHand(it) }
            you.resolves(wall)
            opponent.resolves(damageSpell(3), wall)
            wall.damage shouldBe 3
            opponent.life shouldBe 20
        }
        fact("a redirect consumes the announced X over successive damage events") {
            val wall = you.controls(creature(0, 5))
            val redirect = instant("{X}") {
                val eligible = TargetPermanentOrPlayer(permanentFilter = TargetFilter(Filter.CreatureOrPlaneswalker))
                val first = target(eligible)
                val second = target(TargetOther(eligible))
                effect = Effects.RedirectNextDamage(listOf(first), second, DynamicAmounts.xValue())
            }
            you.resolves(redirect, wall, opponent, x = 2)
            opponent.resolves(damageSpell(1), wall)
            opponent.resolves(damageSpell(3), wall)
            wall.damage shouldBe 2
            opponent.life shouldBe 18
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

    section("Preventing all damage from a targeted spell") {
        val shield = targeting(TargetFilter.SpellOnStack) {
            Effects.PreventDamage(it, direction = PreventionDirection.FromTarget, gainLifeFromPrevented = true)
        }

        fact("life is gained for each amount prevented, regardless of recipient") {
            val wall = you.controls(creature(0, 4))
            val blast = opponent.casts(instant {
                val creature = target(TargetFilter.Creature)
                val player = target(Targets.Player)
                effect = Effects.DealDamage(3, creature) then Effects.DealDamage(2, player)
            }, wall, you)
            you.resolves(shield, blast)
            (wall.damage to you.life) shouldBe (0 to 25)
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 24
        }

        fact("damage that cannot be prevented gains no life") {
            opponent.does(Effects.DamageCantBePreventedThisTurn())
            val blast = opponent.casts(damageSpell(3), you)
            you.resolves(shield, blast)
            you.life shouldBe 17
        }

        rule("400.7c", "the shield follows the permanent spell even for damage from its sacrificed permanent") {
            val source = you.casts(artifact {
                activatedAbility {
                    cost = Costs.Free
                    val player = target(Targets.Player)
                    effect = Effects.DealDamage(1, player)
                }
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    val player = target(Targets.Player)
                    effect = Effects.DealDamage(2, player)
                }
            })
            opponent.resolves(shield, source)
            you.activates(source, opponent)
            resolve()
            opponent.life shouldBe 21
            you.activates(source, opponent, index = 1)
            resolve()
            opponent.life shouldBe 23
            you.does(source) { Effects.Move(it, Zone.BATTLEFIELD) }
            you.activates(source, opponent)
            resolve()
            opponent.life shouldBe 22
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
        rule("615.7", "a finite shield on damage dealt by a source follows it across recipients") {
            val source = opponent.controls(creature(1, 6))
            val wall = you.controls(creature(0, 6))
            you.does(source) {
                Effects.PreventDamage(it, direction = PreventionDirection.FromTarget, amount = Amount.Fixed(3))
            }
            you.does(source) { Effects.DealDamage(1, it) }
            source.damage shouldBe 1
            opponent.does(source, wall) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            wall.damage shouldBe 0
            opponent.does(source, you) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            you.life shouldBe 19
        }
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

    section("Preventing an amount of each creature's combat damage to you and your creatures") {
        fun cover(amount: Int) = PreventDamage(
            Amount.Fixed(amount), pooledPerSource = true, appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.AnyOf(listOf(Recipient.You, Recipient.CreatureYouControl)),
                source = Filter.Creature, damageType = DamageType.Combat,
            ),
        )

        /** Answers each question about "n damage" with how much of it to prevent. */
        fun Game.divide(vararg shares: Pair<Int, Int>) {
            advanceToDecision()
            val left = shares.toMap().toMutableMap()
            while (decision is ChooseNumberDecision && left.values.sum() > 0) {
                val asked = pending<ChooseNumberDecision>()
                asked.playerId shouldBe you.id
                val damage = left.keys.single { "'s $it damage" in asked.prompt }
                chooseNumber(left.remove(damage)!!)
            }
        }

        /** The opponent's 9/9 trampler assigns 3 and 2 to your blockers and 4 to you. */
        fun Game.trample(vararg keywords: Keyword): List<Obj> {
            val rhino = opponent.controls(creature(9, 9, Keyword.TRAMPLE, *keywords))
            val big = you.controls(creature(0, 3))
            val small = you.controls(creature(0, 2))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(rhino)
            block(big to rhino, small to rhino)
            assign(rhino to big to 3, rhino to small to 2, rhino to you to 4)
            return listOf(big, small)
        }

        rule("615.10", "applies to every creature separately, without a question") {
            you.controls(replacing(cover(2)))
            val attackers = listOf(1, 4).map { opponent.controls(creature(it, it)) }.toTypedArray()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(*attackers)
            combatDamage()
            you.life shouldBe 18
        }
        rule("615.10", "applies in both combat damage steps") {
            you.controls(replacing(cover(2)))
            val attacker = opponent.controls(creature(3, 3, Keyword.DOUBLE_STRIKE))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            combatDamage()
            you.life shouldBe 18
        }
        fact("is divided by you among everything a creature damages, before any damage is dealt") {
            you.controls(replacing(cover(3)))
            val (big, small) = trample()
            pending<ChooseNumberDecision>()
            (you.life to big.damage) shouldBe (20 to 0)
            divide(3 to 1, 2 to 0, 4 to 2)
            listOf(big.damage, small.zone, you.life) shouldBe listOf(2, Zone.GRAVEYARD, 18)
        }
        fact("can all be spent on one recipient") {
            you.controls(replacing(cover(3)))
            val (big, small) = trample()
            divide(3 to 0, 2 to 0, 4 to 3)
            listOf(big.zone, small.zone, you.life) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD, 19)
        }
        fact("needs no division when it covers all the damage") {
            you.controls(replacing(cover(9)))
            val (big, small) = trample()
            combatDamage()
            listOf(big.damage, small.damage, you.life) shouldBe listOf(0, 0, 20)
        }
        fact("needs no division when something else prevents all the damage") {
            you.controls(replacing(cover(3)))
            you.controls(replacing(PreventDamage(appliesTo = EventPattern.DamageEvent(damageType = DamageType.Combat))))
            val (big, small) = trample()
            combatDamage()
            listOf(big.damage, small.damage, you.life) shouldBe listOf(0, 0, 20)
        }
        fact("reduces what blockers deal to your attackers, together for one that blocks two") {
            you.controls(replacing(cover(3)))
            val attackers = List(2) { you.controls(creature(1, 9)) }
            val blocker = opponent.controls(creature(6, 9) { staticAbility { ability = CanBlockAnyNumber() } })
            attack(*attackers.toTypedArray())
            block(blocker to attackers[0], blocker to attackers[1])
            assign(blocker to attackers[0] to 4, blocker to attackers[1] to 2)
            divide(4 to 2, 2 to 1)
            attackers.map { it.damage } shouldBe listOf(2, 1)
            combatDamage()
            blocker.damage shouldBe 2
        }
        fact("leaves noncombat damage alone") {
            you.controls(replacing(cover(3)))
            val pinger = opponent.controls(creature(2, 2))
            opponent.does(pinger, you) { a, p -> Effects.DealDamage(2, p, damageSource = a) }
            you.life shouldBe 18
        }
        rule("615.12", "does nothing against damage that can't be prevented") {
            you.controls(replacing(cover(3)))
            you.controls(replacing(DamageCantBePrevented()))
            val (big, small) = trample()
            combatDamage()
            listOf(big.zone, small.zone, you.life) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD, 16)
        }
        rule("616.1f", "applies once for each such effect") {
            you.controls(replacing(cover(1)))
            you.controls(replacing(cover(2)))
            val attackers = listOf(2, 5).map { opponent.controls(creature(it, it)) }.toTypedArray()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(*attackers)
            combatDamage()
            you.life shouldBe 18
        }
        rule("616.1f", "divides each such effect on its own") {
            repeat(2) { you.controls(replacing(cover(1))) }
            val (_, small) = trample()
            divide(3 to 0, 2 to 1)
            divide(3 to 0, 1 to 0, 4 to 1)
            (small.damage to you.life) shouldBe (1 to 17)
        }
        rule("616.1", "is ordered by you against another prevention on one of the recipients") {
            you.controls(replacing(cover(3)))
            you.controls(replacing(PreventDamage(Amount.Fixed(1), appliesTo = EventPattern.DamageEvent(recipient = Recipient.You))))
            val (big, _) = trample()
            pending<ChooseOptionDecision>().playerId shouldBe you.id
            chooseOption("prevent 1 damage")
            // Trample's 4 to you is 3 now, like the damage to the bigger blocker.
            while (decision is ChooseNumberDecision) chooseNumber(if ("to you" in pending<ChooseNumberDecision>().prompt) 3 else 0)
            (big.zone to you.life) shouldBe (Zone.GRAVEYARD to 20)
        }
        rule("614.5", "isn't applied again to damage redirected to you afterwards") {
            you.controls(replacing(cover(2)))
            val guard = you.controls(creature(0, 9) { replacementEffect(RedirectDamage(EffectTarget.Controller, EventPattern.DamageEvent(recipient = Recipient.Self))) })
            val attacker = opponent.controls(creature(5, 5))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            block(guard to attacker)
            advanceToDecision()
            chooseOption("prevent")
            combatDamage()
            (guard.damage to you.life) shouldBe (0 to 17)
        }
        fact("prevents nothing at 0") {
            you.controls(replacing(cover(0)))
            val (big, small) = trample()
            combatDamage()
            listOf(big.zone, small.zone, you.life) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD, 16)
        }
    }

    section("Preventing all damage to a creature, with a +1/+1 counter for each 1 prevented") {
        fun braced(it: EffectTarget, combatOnly: Boolean = false, sources: PreventionSourceFilter = PreventionSourceFilter.AnySource) =
            Effects.PreventDamage(it, combatOnly = combatOnly, sources = sources,
                onPrevented = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), it))
        val brace = targeting(TargetFilter(Filter.Creature and Filter.Multicolored)) { braced(it) }
        fun gold(power: Int, toughness: Int, vararg keywords: Keyword) = creature(power, toughness, *keywords, cost = "{G}{W}")
        fun Obj.damageAndCounters() = damage to counters()
        /** Your creature [it] attacks and [enemies] all block it. */
        fun Game.fights(it: Obj, vararg enemies: Obj) {
            attack(it)
            block(*enemies.map { enemy -> enemy to it }.toTypedArray())
            combatDamage()
        }

        rule("615.5", "each time it would be dealt damage this turn, as many as that time") {
            val bear = you.controls(gold(2, 2)).also { you.resolves(brace, it) }
            opponent.resolves(damageSpell(3), bear)
            bear.damageAndCounters() shouldBe (0 to 3)
            opponent.resolves(damageSpell(4), bear)
            bear.damageAndCounters() shouldBe (0 to 7)
        }
        rule("615.13", "once for the combat damage several creatures deal it at once") {
            you.controls(replacing(ModifyCounterPlacement()))
            val bear = you.controls(gold(2, 2)).also { you.resolves(brace, it) }
            fights(bear, opponent.controls(creature(2, 9)), opponent.controls(creature(3, 9)))
            bear.damageAndCounters() shouldBe (0 to 6)
        }
        rule("510.4", "in time for regular combat damage, for the first-strike damage prevented") {
            val bear = you.controls(gold(1, 1)).also { you.resolves(brace, it) }
            val enemy = opponent.controls(creature(2, 9, Keyword.FIRST_STRIKE))
            fights(bear, enemy)
            (bear.damageAndCounters() to enemy.damage) shouldBe ((0 to 2) to 3)
        }
        rule("615.12", "but damage that can't be prevented is dealt, for no counters") {
            val bear = you.controls(gold(2, 9)).also { you.resolves(brace, it) }
            opponent.does(bear) { Effects.DealDamage(3, it, cantBePrevented = true) }
            bear.damageAndCounters() shouldBe (3 to 0)
            opponent.resolves(damageSpell(2), bear)
            bear.damageAndCounters() shouldBe (3 to 2)
        }
        rule("615.12", "counting only the damage that can be prevented of what it is dealt at once") {
            val bear = you.controls(gold(2, 9)).also { you.resolves(brace, it) }
            opponent.controls(replacing(DamageCantBePrevented(EventPattern.DamageEvent(source = Filter.Creature.withKeyword(Keyword.REACH)))))
            fights(bear, opponent.controls(creature(2, 9, Keyword.REACH)), opponent.controls(creature(3, 9)))
            bear.damageAndCounters() shouldBe (2 to 3)
        }
        fact("while a creature damaged along with it is dealt its damage") {
            val (bear, other) = List(2) { you.controls(gold(2, 9)) }
            you.resolves(brace, bear)
            opponent.resolves(spell(Patterns.Group.dealDamageToAll(2, Group(Filter.Creature))))
            (bear.damageAndCounters() to other.damageAndCounters()) shouldBe ((0 to 2) to (2 to 0))
        }
        rule("514.2", "this turn only") {
            val bear = you.controls(gold(2, 9)).also { you.resolves(brace, it) }
            opponent.resolves(damageSpell(1), bear)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(damageSpell(3), bear)
            bear.damageAndCounters() shouldBe (3 to 1)
        }
        rule("400.7", "not once it has left the battlefield and come back") {
            val bear = you.controls(gold(2, 9)).also { you.resolves(brace, it) }
            you.does(bear) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            opponent.resolves(damageSpell(3), bear)
            bear.damageAndCounters() shouldBe (3 to 0)
        }
        rule("608.2b", "if it is still multicolored as the spell resolves, and whatever it is after that") {
            val (early, late) = List(2) { you.controls(gold(2, 9)) }
            fun turnsGreen(it: Obj) = opponent.casts(targeting(TargetFilter.Creature) { Effects.ChangeColor(it, setOf(Color.GREEN)) }, it)
            you.casts(brace, early)
            turnsGreen(early)
            resolve()
            you.resolves(brace, late)
            turnsGreen(late)
            resolve()
            for (it in listOf(early, late)) opponent.resolves(damageSpell(3), it)
            (early.damageAndCounters() to late.damageAndCounters()) shouldBe ((3 to 0) to (0 to 3))
        }
        rule("615.6", "and just once with two such shields, without a question") {
            val bear = you.controls(gold(2, 2))
            repeat(2) { you.resolves(brace, bear) }
            opponent.resolves(damageSpell(3), bear)
            bear.damageAndCounters() shouldBe (0 to 3)
            fights(bear, opponent.controls(creature(2, 9)), opponent.controls(creature(3, 9)))
            bear.damageAndCounters() shouldBe (0 to 8)
        }
        rule("616.1", "or none, if its controller applies another prevention first") {
            val bear = you.controls(gold(2, 2)).also { you.resolves(brace, it) }
            you.does(bear) { Effects.PreventNextDamage(2, it) }
            opponent.casts(damageSpell(3), bear)
            resolve()
            decision!!.playerId shouldBe you.id
            chooseOption("prevent 2 damage")
            bear.damageAndCounters() shouldBe (0 to 1)
        }
        fact("of combat damage, or damage from some sources, if it says so") {
            val (one, other) = List(2) { you.controls(creature(2, 9)) }
            you.does(one) { braced(it, combatOnly = true) }
            you.does(other) { braced(it, sources = PreventionSourceFilter.Matching(Filter.Creature)) }
            for (it in listOf(one, other)) opponent.resolves(damageSpell(1), it)
            val enemies = List(2) { opponent.controls(creature(2, 9)) }
            attack(one, other)
            block(enemies[0] to one, enemies[1] to other)
            combatDamage()
            for (it in listOf(one, other)) it.damageAndCounters() shouldBe (1 to 2)
        }
    }
})
