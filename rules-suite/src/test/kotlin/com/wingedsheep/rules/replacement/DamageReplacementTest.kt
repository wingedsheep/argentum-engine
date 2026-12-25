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
import com.wingedsheep.sdk.scripting.EventPattern.DamageEvent

/** Replacement and prevention effects that change damage, and the order they apply in. */
class DamageReplacementTest : RulesTest({

    val creatures = Filter.Creature
    val any = DamageEvent()
    val toYou = DamageEvent(recipient = Recipient.You)
    val toIt = DamageEvent(recipient = Recipient.Self)

    /** Three damage dealt to you while you control [effects] leaves you at [life], in combat or out of it. */
    fun Section.shotFor3(words: String, vararg effects: ReplacementEffect, life: Int) {
        fact(words) {
            effects.forEach { you.controls(replacing(it)) }
            opponent.resolves(damageSpell(3), you)
            you.life shouldBe life
        }
        fact("$words, in combat") {
            effects.forEach { you.controls(replacing(it)) }
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            combatDamage()
            you.life shouldBe life
        }
    }

    section("A different amount") {
        shotFor3("doubled", DoubleDamage(appliesTo = any), life = 14)
        shotFor3("halved, rounded down", HalveDamage(appliesTo = any), life = 19)
        shotFor3("more", ModifyDamageAmount(2, appliesTo = any), life = 15)
        shotFor3("less", ModifyDamageAmount(-1, appliesTo = any), life = 18)
        shotFor3("at most", CapDamage(1, appliesTo = toYou), life = 19)
        shotFor3("at least", SetMinimumDamage(5, appliesTo = any), life = 15)
        shotFor3("prevented", PreventDamage(appliesTo = toYou), life = 20)
        shotFor3("all but 1 prevented", PreventDamage(allBut = 1, appliesTo = toYou), life = 19)
        shotFor3("half prevented, rounded up", PreventDamage(half = true, appliesTo = toYou), life = 19)
        shotFor3("only from other amounts", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.AtLeast(4))), life = 17)
        shotFor3("only up to an amount", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.AtMost(3))), life = 20)
        shotFor3("only exactly an amount", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.Exactly(3))), life = 20)
        shotFor3("prevented, then you gain life", PreventDamage(appliesTo = toYou, onPrevented = gainLife()), life = 21)
        shotFor3("turned into something else", ReplaceDamageWith(gainLife(2), appliesTo = toYou), life = 22)
        shotFor3("not prevented after all", PreventDamage(appliesTo = toYou), DamageCantBePrevented(), life = 17)
        rule("616.1", "the affected player chooses the order") {
            you.controls(replacing(DoubleDamage(appliesTo = any)))
            you.controls(replacing(ModifyDamageAmount(-1, appliesTo = any)))
            opponent.casts(damageSpell(3), you)
            resolve()
            decision!!.playerId shouldBe you.id
            chooseOption(0)
            you.life shouldBeIn listOf(15, 16)
        }
        rule("120.3", "combat damage and noncombat damage are told apart") {
            you.controls(replacing(PreventDamage(appliesTo = DamageEvent(damageType = DamageType.NonCombat))))
            opponent.resolves(damageSpell(3), you)
            you.life shouldBe 20
            attack(you.controls(creature(2, 2)))
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("614.1a", "doubled only between two chosen players", players = 3) {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.PLAYER, playerPair = true))
                replacementEffect(DoubleDamage(appliesTo = DamageEvent(), betweenChosenPlayers = true))
            })
            resolveTop()
            chooseOption(0) // you and the opponent
            you.resolves(damageSpell(1), opponent)
            you.resolves(damageSpell(1), thirdPlayer)
            (opponent.life to thirdPlayer.life) shouldBe (18 to 19)
        }
        rule("109.5", "a creature you made strong against your opponents isn't against you", players = 3) {
            val (one, other) = List(2) { opponent.controls(creature(2, 2)) }
            for (creature in listOf(one, other)) you.does(creature) {
                Effects.GrantReplacementEffect(
                    DoubleDamage(appliesTo = DamageEvent(recipient = Recipient.Opponent, source = Filter.Creature.sourceItself(), damageType = DamageType.Combat), multiplier = 3),
                    it, Duration.UntilYourNextTurn, yours = true,
                )
            }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attackEach(one to you, other to thirdPlayer)
            combatDamage()
            (you.life to thirdPlayer.life) shouldBe (18 to 14)
        }
    }

    section("Somewhere else") {
        rule("614.9", "redirected to a permanent") {
            val wall = you.controls(creature(0, 8) { replacementEffect(RedirectDamage(EffectTarget.Self, toYou)) })
            opponent.resolves(damageSpell(3), you)
            listOf(you.life, wall.damage) shouldBe listOf(20, 3)
        }
    }

    section("Damage to a permanent") {
        fact("costs a counter instead, one for all of it or one for each") {
            val hydra = you.controls(creature(0, 1) { replacementEffect(PreventDamageByRemovingCounter()) })
                .withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            val spike = you.controls(creature(0, 1) { replacementEffect(PreventDamagePerCounter(CounterType.CHARGE)) })
                .withCounters(CounterType.CHARGE, 2)
            listOf(hydra, spike).forEach { opponent.resolves(damageSpell(2), it) }
            listOf(hydra, spike).map { it.damage } shouldBe listOf(0, 0)
            listOf(hydra.counters(), spike.counters(CounterType.CHARGE)) shouldBe listOf(2, 0)
        }
        fact("two blockers cost one counter, and a later unpreventable hit still costs another") {
            val attacker = you.controls(creature(0, 0) { replacementEffect(PreventDamageByRemovingCounter()) })
                .withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val (one, two) = List(2) { opponent.controls(creature(2, 3)) }
            attack(attacker)
            block(one to attacker, two to attacker)
            combatDamage()
            (attacker.counters() to attacker.damage) shouldBe (1 to 0)
            you.does(attacker) { Effects.ModifyStats(2, 2, it) }
            opponent.does(attacker) { Effects.DealDamage(1, it, cantBePrevented = true) }
            (attacker.counters() to attacker.damage) shouldBe (0 to 1)
            opponent.resolves(damageSpell(3), attacker)
            (attacker.onBattlefield to attacker.damage) shouldBe (true to 1)
        }
        fact("heals what it was dealt before") {
            val hero = you.controls(creature(3, 3) { replacementEffect(HealOtherDamage(toIt)) })
            repeat(2) { opponent.resolves(damageSpell(2), hero) }
            hero.damage shouldBe 2
        }
        fact("leaves a planeswalker with some loyalty") {
            val walker = you.controls(planeswalker(3) { replacementEffect(LoyaltyDamageFloor(1, appliesTo = toIt)) })
            opponent.resolves(damageSpell(9), walker)
            walker.counters(CounterType.LOYALTY) shouldBe 1
        }
        rule("615.1", "is prevented if its controller wants to") {
            you.controls(replacing(PreventDamage(Amount.Fixed(2), appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer), optional = true)))
            for (prevent in listOf(true, false)) {
                opponent.casts(damageSpell(3), you)
                resolveTop()
                if (prevent) yes() else no()
            }
            you.life shouldBe 16
        }
        rule("615.1", "is prevented as long as counters last") {
            val conjurant = you.controls(creature(0, 1) {
                replacementEffect(PreventDamageByRemovingCounter(removalAmount = CounterRemovalAmount.EqualToDamage, requiresCounter = true))
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            opponent.resolves(damageSpell(2), conjurant)
            (conjurant.counters() to conjurant.damage) shouldBe (1 to 0)
        }
        fact("a creature it damaged can't be regenerated") {
            val shaman = you.controls(creature(2, 2))
            you.does(shaman) { Effects.GrantStaticAbility(CreaturesDamagedBySourceAreDoomed(exileInsteadOfDying = false), it) }
            val troll = opponent.controls(creature(2, 2))
            opponent.does(troll) { Effects.Regenerate(it) }
            attack(shaman)
            block(troll to shaman)
            combatDamage()
            troll.zone shouldBe Zone.GRAVEYARD
        }
        rule("122.1c", "a shield counter stays when its controller has something else prevent the damage, and goes when nothing did") {
            val shielded = opponent.controls(creature(2, 2)).withCounters(CounterType.SHIELD, 1)
            opponent.does(shielded) { Effects.PreventNextDamage(Amount.Fixed(3), it) }
            you.resolves(damageSpell(3), shielded)
            chooseOption(1)
            shielded.counters(CounterType.SHIELD) shouldBe 1
            you.resolves(damageSpell(3), shielded)
            (shielded.counters(CounterType.SHIELD) to shielded.damage) shouldBe (0 to 0)
        }
        rule("615.1", "by a shield you may use, which isn't asked about when it would prevent nothing") {
            val pieces = DynamicAmounts.battlefield(Player.You, Filter.Artifact).count()
            you.controls(replacing(PreventDamage(amount = pieces, appliesTo = EventPattern.DamageEvent(recipient = Recipient.You), optional = true)))
            opponent.resolves(damageSpell(3), you)
            (decision to you.life) shouldBe (null to 17)
            repeat(2) { you.controls(artifact()) }
            for ((answer, life) in listOf(true to 16, false to 13)) {
                opponent.resolves(damageSpell(3), you)
                if (answer) yes() else no()
                resolve()
                you.life shouldBe life
            }
        }
    }
})
