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

/** Statics about once-only abilities, unspent mana and assist. */
class OnceEachTurnDiscountsTest : RulesTest({
    section("Unspent mana") {
        fact("costs its owner that much life") {
            you.controls(static(LoseLifeForUnspentMana))
            opponent.addMana("{R}{R}")
            advanceTo(Step.BEGIN_COMBAT)
            opponent.life shouldBe 18
            you.life shouldBe 20
        }
    }

    section("The first once-only ability each turn costs nothing") {
        for ((kind, words) in listOf(OnceOnlyAbilityKind.EXHAUST to "exhaust", OnceOnlyAbilityKind.POWER_UP to "power-up")) fact(words) {
            fun racer() = you.controls(creature(1, 1) {
                activatedAbility {
                    isExhaust = kind == OnceOnlyAbilityKind.EXHAUST
                    isPowerUp = kind == OnceOnlyAbilityKind.POWER_UP
                    cost = Costs.Mana("{3}")
                    effect = gainLife()
                }
            })
            you.controls(static(FreeFirstOnceOnlyAbilityEachTurn(kind)))
            val (first, second) = racer() to racer()
            you.activates(first)
            resolve()
            you.life shouldBe 21
            illegal { you.activates(second) }
            you.addMana("{3}")
            you.activates(second)
            resolve()
            you.life shouldBe 22
        }
    }

    section("Assist") {
        /** You announce a {2}{G} spell with only {G}, and an opponent who has {2} is asked. */
        fun Game.asksForHelp(grant: GrantAssist = GrantAssist()): Obj {
            you.controls(static(grant))
            val bear = you.holds(creature(2, 2, cost = "{2}{G}"))
            you.addMana("{G}")
            opponent.addMana("{2}")
            givePriorityTo(you)
            submit(CastSpell(you.id, bear.id, paymentStrategy = PaymentStrategy.FromPool))
            return bear
        }
        rule("702.132a", "another player may pay for the generic mana") {
            val bear = asksForHelp()
            chooseOption(1)
            decision!!.playerId shouldBe opponent.id
            chooseOption("Pay {2}")
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            bear.onBattlefield shouldBe true
            (you.floatingMana to opponent.floatingMana) shouldBe (0 to 0)
        }
        rule("702.132a", "or decline, and a spell its caster can't afford alone goes back") {
            val bear = asksForHelp()
            chooseOption(1)
            chooseOption("Decline")
            bear.zone shouldBe Zone.HAND
            (you.floatingMana to opponent.floatingMana) shouldBe (1 to 2)
        }
        rule("702.132a", "is no use when even one other player's mana leaves the caster short") {
            you.controls(static(GrantAssist()))
            val giant = you.holds(creature(4, 4, cost = "{4}{G}"))
            you.addMana("{G}")
            opponent.addMana("{2}")
            givePriorityTo(you)
            you.canCast(giant) shouldBe false
        }
        fact("on your own turn only") {
            you.controls(static(GrantAssist(duringYourTurnOnly = true)))
            val trick = you.holds(instant("{2}{G}") { effect = gainLife() })
            fun offered(): Boolean { you.addMana("{G}"); opponent.addMana("{2}"); givePriorityTo(you); return you.canCast(trick) }
            offered() shouldBe true
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            offered() shouldBe false
        }
        fact("with something for having been helped") {
            asksForHelp(GrantAssist(firstSpellOnly = true, duringYourTurnOnly = true, whenAssisted = gainLife()))
            chooseOption(1)
            chooseOption("Pay {2}")
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            you.life shouldBe 21
            // The second spell of the turn has no assist.
            illegal { you.casts(creature(2, 2, cost = "{2}{G}"), paying = "{G}") }
        }
    }
})
