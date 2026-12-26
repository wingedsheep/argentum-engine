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

    section("Mana from another player's permanent") {
        rule("605.3a", "an ability any player may activate is worth asking about, and can pay") {
            val cache = opponent.controls(artifact {
                activatedAbility {
                    this.cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE)
                    manaAbility = true
                    effect = Effects.AddColorlessMana(1)
                    restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                }
                activatedAbility { this.cost = Costs.SacrificeSelf; manaAbility = true; effect = Effects.AddColorlessMana(3) }
            }).withCounters(CounterType.CHARGE, 1)
            fun tax(amount: String): Obj {
                val spell = you.casts(spell(gainLife(5)))
                opponent.casts(targeting(TargetFilter.SpellOnStack) { Effects.CounterUnlessPays(amount) }, spell)
                resolveTop()
                return spell
            }
            tax("{2}")
            decision shouldBe null
            you.life shouldBe 20
            tax("{1}")
            if (decision is YesNoDecision) yes()
            you.activates(cache)
            pay()
            resolve()
            you.life shouldBe 25
            cache.counters(CounterType.CHARGE) shouldBe 0
        }
    }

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

    /** "{1}, {T}: Add {B}{R}", after any [free] ability. */
    fun filter(free: Effect? = null) = artifact {
        if (free != null) activatedAbility { this.cost = Costs.Tap; effect = free; manaAbility = true }
        activatedAbility {
            this.cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
            effect = Effects.AddMana(Color.BLACK) then Effects.AddMana(Color.RED)
            manaAbility = true
        }
    }
    fun growth(color: Color?) = aura(enchants = TargetFilter.Land) {
        staticAbility { ability = AdditionalManaOnTap(color, DynamicAmounts.fixed(1), anyColor = color == null) }
    }

    for ((what, ask) in asks) section("Asked $what") {
        rule("602.2b", "a source with a mana cost of its own isn't tapped for nothing") {
            val forest = you.controls(forest())
            val filter = you.controls(filter())
            val gotIt = ask()
            if (decision is YesNoDecision) yes()
            pending<SelectManaSourcesDecision>().availableSources.map { it.entityId } shouldBe listOf(forest.id)
            illegal { payWith(filter) }
            illegal { payWith(filter, forest) }
            you.activates(forest)
            you.activates(filter)
            pay()
            gotIt() shouldBe true
            listOf(forest, filter).all { it.isTapped } shouldBe true
            you.floatingMana shouldBe 0
        }
        rule("602.2b", "picked, it makes only what a tap alone makes") {
            val sources = listOf(you.controls(filter(free = Effects.AddColorlessMana(1))), you.controls(mountain()))
            val gotIt = ask()
            if (decision is YesNoDecision) yes()
            illegal { payWith(sources[0]) }
            payWith(*sources.toTypedArray())
            gotIt() shouldBe true
            you.floatingMana shouldBe 0
        }
        for ((aura, color) in mapOf("red" to Color.RED, "any color" to null)) for (picked in listOf(true, false)) {
            rule("605.4a", "an enchanted land's extra mana of $aura pays too, ${if (picked) "picked" else "tapped for you"}") {
                val forest = you.controls(forest())
                you.resolves(growth(color), forest)
                val gotIt = ask()
                if (decision is YesNoDecision) yes()
                if (picked) payWith(forest) else pay()
                gotIt() shouldBe true
                you.floatingMana shouldBe 0
            }
        }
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

    section("Picked by hand") {
        /** You may pay [price] to gain 5 life, by tapping [picked]. */
        fun Game.pays(price: String, vararg picked: Obj) {
            you.casts(spell(Effects.MayPay(ManaCost.parse(price), gainLife(5))))
            resolveTop()
            if (decision is YesNoDecision) yes()
            payWith(*picked)
            resolve()
            (you.life to you.floatingMana) shouldBe (25 to 0)
        }
        rule("106.1", "a land that makes {B} or {C}{C} makes the {C}{C} when that is what pays") {
            pays("{2}", you.controls(land {
                activatedAbility { this.cost = Costs.Tap; effect = Effects.AddMana(Color.BLACK); manaAbility = true }
                activatedAbility { this.cost = Costs.Tap; effect = Effects.AddColorlessMana(2); manaAbility = true }
            }))
        }
        rule("106.1", "a pain land pays {C} with its colorless mana, and generic mana without the damage") {
            for (price in listOf("{C}", "{1}")) {
                val before = you.life
                pays(price, you.controls(land {
                    activatedAbility {
                        this.cost = Costs.Tap
                        effect = Effects.AddMana(Color.RED) then Effects.DealDamage(1, EffectTarget.Controller)
                        manaAbility = true
                    }
                    activatedAbility { this.cost = Costs.Tap; effect = Effects.AddColorlessMana(1); manaAbility = true }
                }))
                you.does(Effects.LoseLife(you.life - before, EffectTarget.Controller))
            }
        }
        fun Game.waste() = you.controls(land { activatedAbility { this.cost = Costs.Tap; effect = Effects.AddColorlessMana(1); manaAbility = true } })
        fun colorlessBonus() = static(AdditionalManaOnSourceTap(
            sourceFilter = Filter.Permanent.youControl(), color = null, whenProducing = TappedForManaType.COLORLESS))
        rule("605.4a", "an additional {C} for tapping it for {C} pays too") {
            you.controls(colorlessBonus())
            pays("{2}", waste())
        }
        fun Game.makes(vararg colors: Color, colorless: Int = 0) = you.controls(land {
            for (color in colors) activatedAbility { this.cost = Costs.Tap; effect = Effects.AddMana(color); manaAbility = true }
            if (colorless > 0) activatedAbility { this.cost = Costs.Tap; effect = Effects.AddColorlessMana(colorless); manaAbility = true }
        })
        rule("106.1", "each source makes what the others can't, in whichever order they are picked") {
            for (reversed in listOf(false, true)) {
                fun inOrder(vararg picked: Obj) = (if (reversed) picked.reversed() else picked.toList()).toTypedArray()
                fun paysAll(price: String, vararg picked: Obj) {
                    val life = you.life
                    you.casts(spell(Effects.MayPay(ManaCost.parse(price), gainLife(5))))
                    resolveTop()
                    if (decision is YesNoDecision) yes()
                    payWith(*inOrder(*picked))
                    resolve()
                    (you.life - life to you.floatingMana) shouldBe (5 to 0)
                }
                paysAll("{1}{G}", makes(Color.GREEN, colorless = 1), makes(Color.BLACK))
                paysAll("{B}{2}", makes(Color.BLACK, colorless = 2), makes(colorless = 2))
                paysAll("{W}{U}", makes(Color.WHITE, Color.BLUE), makes(Color.WHITE))
                paysAll("{W}{U}{B}", makes(Color.WHITE, Color.BLUE), makes(Color.WHITE, Color.BLACK), makes(Color.WHITE))
            }
        }
        rule("605.4a", "a source tapped for a color gets no additional {C}, so it can't pay {1}{G} alone") {
            you.controls(colorlessBonus())
            val source = makes(Color.GREEN, colorless = 1)
            you.casts(spell(Effects.MayPay(ManaCost.parse("{1}{G}"), gainLife(5))))
            resolveTop()
            if (decision is YesNoDecision) yes()
            if (decision is SelectManaSourcesDecision) payWith(source)
            resolve()
            you.life shouldBe 20
        }
        fun Game.paidForYou(price: String): Boolean {
            val life = you.life
            you.casts(spell(Effects.MayPay(ManaCost.parse(price), gainLife(5))))
            resolveTop()
            if (decision is YesNoDecision) yes()
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            return you.life == life + 5
        }
        rule("605.4a", "auto-pay taps the source with an additional {C} for {C}, and another for the color") {
            you.controls(colorlessBonus())
            makes(Color.GREEN, colorless = 1)
            you.controls(creature(1, 1) { activatedAbility { this.cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN); manaAbility = true } })
            paidForYou("{G}{2}") shouldBe true
        }
        rule("605.4a", "auto-pay makes {C} and its additional {C} to pay a source's own {1}") {
            you.controls(colorlessBonus())
            makes(Color.GREEN, colorless = 1)
            you.controls(filter())
            paidForYou("{B}{1}") shouldBe true
        }
        rule("605.4a", "auto-pay makes {C} and its additional {C} beside an Aura's color") {
            you.controls(colorlessBonus())
            val source = makes(Color.GREEN, colorless = 1)
            you.resolves(growth(Color.RED), source)
            paidForYou("{R}{2}") shouldBe true
        }
        rule("605.4a", "auto-pay still taps it for a color when the cost needs one") {
            you.controls(colorlessBonus())
            val source = makes(Color.GREEN, colorless = 1)
            you.resolves(growth(Color.RED), source)
            paidForYou("{R}{G}") shouldBe true
        }
        rule("605.4a", "auto-pay still taps it for a color when the other source is needed for its own") {
            you.controls(colorlessBonus())
            makes(Color.GREEN, colorless = 1)
            makes(Color.GREEN, Color.BLUE)
            paidForYou("{G}{U}") shouldBe true
        }
        rule("605.4a", "a source that can make {C} or a color pays {2} by making {C} and its additional {C}") {
            you.controls(colorlessBonus())
            pays("{2}", makes(Color.GREEN, colorless = 1))
        }
        rule("605.4a", "an additional {C} pays a source's own {1} when it's all paid for you") {
            you.controls(colorlessBonus())
            val sources = listOf(waste(), you.controls(filter()))
            you.casts(spell(Effects.MayPay(ManaCost.parse("{C}{B}"), gainLife(5))))
            resolveTop()
            if (decision is YesNoDecision) yes()
            pay()
            resolve()
            sources.all { it.isTapped } shouldBe true
            (you.life to you.floatingMana) shouldBe (25 to 1)
        }
    }

    section("Paid for you") {
        rule("602.2b", "a source with a mana cost of its own has it paid too, unlike when picked") {
            val sources = listOf(you.controls(forest()), you.controls(filter()))
            val gotIt = asks.getValue("for an effect that offers something")()
            if (decision is YesNoDecision) yes()
            pending<SelectManaSourcesDecision>().autoPayable shouldBe true
            pay()
            gotIt() shouldBe true
            sources.all { it.isTapped } shouldBe true
            you.floatingMana shouldBe 0
        }
    }
})
