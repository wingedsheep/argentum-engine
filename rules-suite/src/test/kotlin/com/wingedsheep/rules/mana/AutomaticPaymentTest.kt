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
/**
 * Mana the engine finds for you: whether a spell is offered, and which sources are tapped for it.
 * Paying by hand and from ordinary lands is checked for every cast in every other test.
 */
class AutomaticPaymentTest : RulesTest({

    fun making(effect: Effect, cost: AbilityCost = Costs.Tap): CardBuilder.() -> Unit =
        { activatedAbility { this.cost = cost; manaAbility = true; this.effect = effect } }

    /** Mana sources, by the letters the tables below use. */
    val sources: Map<Char, CardDefinition> = mapOf(
        'W' to land("Basic Land — Plains", name = "White"),
        'R' to land("Basic Land — Mountain", name = "Red"),
        'S' to land("Basic Snow Land — Mountain", name = "Snow red"),
        'D' to land("Land — Plains Mountain", name = "White or red"),
        'P' to land(name = "Red for a life", text = making(Effects.AddMana(Color.RED), Costs.Composite(Costs.Tap, Costs.PayLife(1)))),
        'E' to creature(1, 1, text = making(Effects.AddMana(Color.RED))),
        'O' to artifact(text = making(Effects.AddMana(Color.RED, restriction = ManaRestriction.CreatureSpellsOnly))),
        'C' to artifact(text = making(Effects.AddColorlessMana(2))),
        'A' to artifact(text = making(Effects.AddAnyColorMana(2))),
        'B' to artifact(text = making(Effects.AddManaOfDifferentColors(2))),
        'F' to artifact(text = making(Effects.AddMana(Color.WHITE) then Effects.AddMana(Color.RED), Costs.Composite(Costs.Mana("{1}"), Costs.Tap))),
        'T' to artifact(text = making(Effects.AddAnyColorMana(1), Costs.Composite(Costs.Tap, Costs.SacrificeSelf))),
    )

    fun Game.have(letters: String) = letters.map { it to you.controls(sources.getValue(it)) }
    fun gaining(cost: String) = spell(gainLife(), cost)
    fun bear(cost: String) = creature(2, 2, cost = cost)
    val auto: CastSpell.() -> CastSpell = { copy(paymentStrategy = PaymentStrategy.AutoPay) }

    /** A spell for [cost] is offered with [having] around, and taps exactly [spending]. */
    fun Section.pays(words: String, cost: String, having: String, spending: String = having, x: Int? = null, card: (String) -> CardDefinition = ::gaining) =
        fact("$cost with $words") {
            val all = have(having)
            val spell = you.holds(card(cost))
            you.canCast(spell) shouldBe true
            you.casts(spell, x = x, paying = "", with = auto)
            all.filter { (_, source) -> source.isTapped || !source.onBattlefield }.map { it.first }.sorted() shouldBe spending.toList().sorted()
        }

    /** A spell for [cost] is neither offered nor payable with [having] around. */
    fun Section.cannotPay(words: String, cost: String, having: String, x: Int? = null, card: (String) -> CardDefinition = ::gaining) =
        fact("not $cost with $words") {
            have(having)
            val spell = you.holds(card(cost))
            if (x == null) you.canCast(spell) shouldBe false
            illegal { you.casts(spell, x = x, paying = "", with = auto) }
        }

    section("One mana each") {
        pays("the lands it needs", "{1}{W}", "RWR", "RW")
        pays("the land that does less", "{R}", "DR", "R")
        pays("a land of either type, whichever is missing", "{W}{R}", "DR")
        pays("the only assignment that works", "{W}{W}{R}{R}", "DWRD")
        cannotPay("a land that can't be two colors at once", "{W}{R}", "DR".take(1))
        pays("lands before creatures", "{1}", "ER", "R")
        pays("what doesn't hurt before what does", "{R}", "PR", "R")
        pays("life, if it has to", "{R}{R}", "PR")
        pays("snow", "{S}{1}", "RS")
        cannotPay("no snow", "{S}", "R")
    }

    section("A source that gives itself up") {
        fact("counts, but is never spent for you") {
            val (_, treasure) = have("RT").map { it.second }
            val spell = you.holds(gaining("{W}{R}"))
            you.canCast(spell) shouldBe true
            illegal { you.casts(spell, paying = "", with = auto) }
            you.activates(treasure)
            chooseColor(Color.WHITE)
            you.resolves(spell, paying = "", with = auto)
            you.life shouldBe 21
        }
        fact("counts for as much as its counters make X") {
            val petals = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.CHARGE)
            you.controls(artifact { activatedAbility {
                xDefinedAs = petals
                cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
                manaAbility = true
                effect = Effects.AddAnyColorMana(DynamicAmounts.xValue())
            } }).withCounters(CounterType.CHARGE, 3)
            you.canCast(you.holds(gaining("{W}{W}{W}"))) shouldBe true
            you.canCast(you.holds(gaining("{W}{W}{W}{W}"))) shouldBe false
        }
    }

    section("Life for mana, as often as you like") {
        /** "Pay 3 life: Add {R}", with no {T}. */
        fun ogre(text: ActivatedAbilityBuilder.() -> Unit = {}) = creature(2, 3) {
            activatedAbility { cost = Costs.PayLife(3); manaAbility = true; effect = Effects.AddMana(Color.RED); text() }
        }
        fun Game.offers(cost: String) = you.canCast(you.holds(gaining(cost)))
        rule("605.3a", "a source with no {T} is asked for, and used by the player, while a spell is paid for") {
            have("R")
            val ogre = you.controls(ogre())
            val spell = you.holds(gaining("{R}{R}{R}"))
            you.canCast(spell) shouldBe true
            you.casts(spell, paying = "", with = auto)
            pending<SelectManaSourcesDecision>().autoPayable shouldBe false
            you.activates(ogre)
            you.activates(ogre)
            pay()
            resolve()
            you.life shouldBe 20 - 6 + 1
            ogre.isTapped shouldBe false
        }
        fact("counts while it is tapped, as often as life allows") {
            you.controls(ogre(), tapped = true)
            you.life = 10
            offers("{R}{R}{R}") shouldBe true
            offers("{R}{R}{R}{R}") shouldBe false
            offers("{W}") shouldBe false
        }
        fact("shares the life with a second one and with a land that hurts") {
            repeat(2) { you.controls(ogre()) }
            you.life = 3
            offers("{R}") shouldBe true
            offers("{R}{R}") shouldBe false
            have("P")
            offers("{R}{R}") shouldBe false
            you.life = 4
            offers("{R}{R}") shouldBe true
        }
        fact("counts once where it works once each turn") {
            you.controls(ogre { restrictions = listOf(ActivationRestriction.OncePerTurn) })
            offers("{R}") shouldBe true
            offers("{R}{R}") shouldBe false
        }
        fact("is left alone while lands are enough") {
            have("RR")
            you.controls(ogre())
            you.resolves(gaining("{R}{R}"), paying = "", with = auto)
            you.life shouldBe 21
        }
        fact("reaches the largest X") {
            you.controls(ogre())
            you.life = 10
            val spell = you.holds(spell(gainLife(), "{X}{R}"))
            driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == spell.id }.maxAffordableX shouldBe 2
        }
    }

    section("Mana for some things only") {
        pays("a creature spell's own mana", "{R}{R}", "OR", card = ::bear)
        cannotPay("mana for creatures", "{R}{R}", "OR")
        pays("mana for creatures left alone", "{R}", "OR", "R")
    }

    section("Several mana at once") {
        pays("a source of two", "{2}", "C")
        pays("a source of two and a land", "{2}{R}", "CR")
        cannotPay("colorless mana", "{1}{R}", "C")
        pays("two of any one color", "{W}{W}", "A")
        cannotPay("two of one color", "{W}{R}", "A")
        pays("two of one color and the other from a land", "{1}{W}{R}", "AR")
        pays("two different colors", "{W}{R}", "B")
        cannotPay("two different colors", "{W}{W}", "B")
        pays("two different colors twice", "{W}{W}{R}{R}", "BB")
        pays("two different colors for anything", "{2}", "B")
        pays("a source that costs mana itself", "{W}{R}", "RF")
        cannotPay("a source that can't pay for itself", "{W}{R}", "F")
    }

    section("Symbols with a choice") {
        pays("either half", "{R/W}{R/W}", "RW")
        pays("either half, leaving the other for what needs it", "{R/W}{R}", "DR")
        pays("two generic instead of the color", "{2/W}", "RR")
        pays("the color instead of two generic", "{2/W}", "RRW", "W")
        pays("a color a source of two makes", "{R/W}{R/W}", "A")
    }

    section("X") {
        pays("as much as was named", "{X}{R}", "RRRR", "RRR", x = 2)
        pays("a source of two", "{X}{R}", "RC", x = 2)
        cannotPay("more than there is", "{X}{R}", "RR", x = 2)
    }

    section("Sacrificing mana sources") {
        for (x in 0..2) fact("flashback taps both Mountains before sacrificing X of them at X = $x") {
            val mountains = have("RR").map { it.second }
            val spell = you.hasInGraveyard(sorcery("{X}{R}{R}", text = {
                keywordAbility(KeywordAbility.flashback("{R}{R}", Costs.additional.SacrificeX(Filters.MountainCard)))
            }) { effect = Effects.GainLife(DynamicAmounts.xValue()) })

            val offer = driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == spell.id }
            offer.affordable shouldBe true
            offer.hasXCost shouldBe true
            offer.minX shouldBe 0
            offer.maxAffordableX shouldBe 2
            offer.additionalCostInfo?.countIsX shouldBe true
            offer.additionalCostInfo?.validSacrificeTargets?.toSet() shouldBe mountains.map { it.id }.toSet()

            val cast = (offer.action as CastSpell).copy(xValue = x, paymentStrategy = PaymentStrategy.AutoPay)
            // The picker is skipped at zero. Both missing and excess sacrifices are illegal.
            fun paying(count: Int) = cast.copy(additionalCostPayment = if (count == 0) null else costs(choosing = mountains.take(count)))
            for (wrong in (0..2) - x) illegal { submit(paying(wrong)) }
            submit(paying(x))
            you.graveyard.toSet() shouldBe mountains.take(x).toSet()
            mountains.drop(x).forEach { it.isTapped shouldBe true }
            resolve()
            you.life shouldBe 20 + x
            spell.zone shouldBe Zone.EXILE
        }

        fact("a source tapped for mana no longer qualifies as an untapped land") {
            val land = have("R").single().second
            val spell = you.holds(sorcery("{R}", text = {
                additionalCost(Costs.additional.SacrificeX(Filter.Land.untapped()))
            }) { effect = Effects.GainLife(DynamicAmounts.xValue()) })
            illegal {
                you.casts(spell, x = 1, paying = "") {
                    copy(paymentStrategy = PaymentStrategy.AutoPay, additionalCostPayment = costs(choosing = listOf(land)))
                }
            }
        }
    }

    section("Extra mana") {
        val growth = aura(enchants = TargetFilter.Land) { staticAbility { ability = AdditionalManaOnTap(Color.GREEN, DynamicAmounts.fixed(1)) } }
        for ((cost, works) in listOf("{G}{R}" to true, "{2}" to true, "{G}{G}" to false)) fact("from an Aura on the land, for $cost") {
            you.resolves(growth, you.controls(sources.getValue('R')))
            val spell = you.holds(gaining(cost))
            you.canCast(spell) shouldBe works
            if (works) you.resolves(spell, paying = "", with = auto)
            you.life shouldBe if (works) 21 else 20
        }
        rule("106.4", "what is left over stays in the pool") {
            val grove = you.controls(land("Basic Land — Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = AdditionalManaOnTap(color = Color.GREEN, amount = Amount.Fixed(3)) } }, grove)
            submit(CastSpell(you.id, you.holds(bear("{G}")).id, paymentStrategy = PaymentStrategy.AutoPay))
            you.floatingMana shouldBe 3
        }
    }
})
