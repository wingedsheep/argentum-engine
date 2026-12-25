package com.wingedsheep.rules.mana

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
/** Being asked for mana by something other than a spell or ability you announce, and every way to answer. */
class ManaPaymentTest : RulesTest({

    val cost = "{1}{R}"

    /** Something that asks you for {1}{R}. Returns whether, once it's over, you got what paying is for. */
    val asks: Map<String, Game.() -> () -> Boolean> = mapOf(
        "to keep a spell from being countered" to {
            val spell = you.casts(spell(gainLife(5)))
            opponent.casts(targeting(TargetFilter.SpellOnStack) { Effects.CounterUnlessPays(cost) }, spell)
            resolveTop(); { resolve(); you.life == 25 }
        },
        "for ward" to {
            val victim = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Ward(WardCost.Mana(cost))) })
            you.casts(destroySpell, victim)
            resolveTop(); { resolve(); victim.inGraveyard }
        },
        "for an effect that offers something" to {
            you.casts(spell(Effects.MayPay(ManaCost.parse(cost), gainLife(5))))
            resolveTop(); { you.life == 25 }
        },
        "to avoid a punishment" to {
            you.casts(spell(Effects.PayOrSuffer(Costs.pay.Mana(cost), Effects.LoseLife(5, EffectTarget.Controller))))
            resolveTop(); { you.life == 20 }
        },
        "to attack" to {
            opponent.controls(static(AttackTax(DynamicAmounts.fixed(2))))
            attack(you.controls(creature(2, 2))); { combatDamage(); opponent.life == 18 }
        },
    )

    fun mountain() = land("Basic Land — Mountain", name = "Peak")
    fun forest() = land("Basic Land — Forest", name = "Grove")

    section("Extra mana from a land can pay an attack tax") {
        for (method in listOf("manual", "automatic")) fact("$method payment counts both units") {
            opponent.controls(static(AttackTax(DynamicAmounts.fixed(2))))
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land.youControl())))
            val grove = you.controls(forest())
            attack(you.controls(creature(2, 2)))
            pending<SelectManaSourcesDecision>().availableSources.single().manaAmount shouldBe 2
            if (method == "automatic") pay() else payWith(grove)
            grove.isTapped shouldBe true
            you.floatingMana shouldBe 0
            combatDamage()
            opponent.life shouldBe 18
        }
    }

    for ((what, ask) in asks) section("Asked $what") {
        rule("605.3a", "lands are tapped for you, or the ones you pick") {
            fun paidBy(pay: (List<Obj>) -> Unit): Boolean {
                val lands = listOf(you.controls(forest()), you.controls(mountain()))
                val spare = you.controls(forest())
                val gotIt = ask()
                if (decision is YesNoDecision) yes()
                pay(lands)
                return gotIt() && lands.all { it.isTapped } && !spare.isTapped
            }
            paidBy { (forest, mountain) -> payWith(forest, mountain) } shouldBe true
        }
        rule("605.3a", "mana made in the meantime counts") {
            val lands = listOf(you.controls(forest()), you.controls(mountain()))
            val gotIt = ask()
            if (decision is YesNoDecision) yes()
            lands.forEach { you.activates(it) }
            pay()
            gotIt() shouldBe true
            you.floatingMana shouldBe 0
        }
        rule("118.3", "too little isn't a payment, and declining is always possible") {
            val forests = List(2) { you.controls(forest()) }
            you.controls(mountain())
            val gotIt = ask()
            if (decision is YesNoDecision) yes()
            if (decision == null) return@rule
            illegal { payWith(forests[0]) }
            declineToPay()
            gotIt() shouldBe false
            forests.any { it.isTapped } shouldBe false
        }
    }
})
