package com.wingedsheep.rules.casting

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

/** A spell, or the permanent it becomes, knows which of its costs was paid: "if its ... cost was paid". */
class WhichCostWasPaidTest : RulesTest({
    val bear = creature(2, 2)

    /** "If [condition], you gain 1 life": a creature that says so when it enters, and a spell that says so as it resolves. */
    fun entering(condition: Condition, cost: String = "{5}", text: CardBuilder.() -> Unit) = creature(2, 2, cost = cost, type = "Creature — Rogue") {
        text()
        triggeredAbility { trigger = Triggers.self.enters(); interveningIf = condition; effect = gainLife() }
    }
    fun resolving(condition: Condition, cost: String = "{5}", text: CardBuilder.() -> Unit) = instant(cost, text = text) { effect = Effects.If(condition, gainLife()) }
    fun Section.onlyIf(words: String, condition: Condition, vararg cards: CardDefinition, cast: Game.(Obj) -> Unit) = fact(words) {
        for (card in cards) {
            val before = you.life
            you.resolves(card, paying = "{5}")
            you.life shouldBe before
            cast(you.holds(card))
            resolve()
            you.life shouldBe before + 1
        }
    }

    section("An alternative cost") {
        fun both(condition: Condition, text: CardBuilder.() -> Unit) = arrayOf(entering(condition, text = text), resolving(condition, text = text))
        onlyIf("surge", Conditions.SurgeCostWasPaid, entering(Conditions.SurgeCostWasPaid) { keywordAbility(KeywordAbility.surge("{1}")) }) {
            you.casts(it, paying = "{1}", with = via(AlternativeCostType.SURGE))
        }
        onlyIf("its own", Conditions.SelfAlternativeCostWasPaid, *both(Conditions.SelfAlternativeCostWasPaid) {
            selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.parse("{1}"))
        }) { you.casts(it, paying = "{1}", with = via(AlternativeCostType.SELF_ALTERNATIVE)) }
        onlyIf("madness", Conditions.MadnessCostWasPaid, *both(Conditions.MadnessCostWasPaid) { madness("{R}") }) {
            you.does(Patterns.Hand.discardHand())
            you.addMana("{R}")
            yes()
        }
        onlyIf("prowl", Conditions.ProwlCostWasPaid, entering(Conditions.ProwlCostWasPaid) { keywordAbility(KeywordAbility.prowl("{1}")) }) {
            attack(you.controls(creature(1, 1, type = "Creature — Rogue")))
            combatDamage()
            you.casts(it, paying = "{1}", with = via(AlternativeCostType.PROWL))
        }
        onlyIf("foretell", Conditions.WasForetold, *both(Conditions.WasForetold) { keywordAbility(KeywordAbility.foretell("{1}")) }) {
            you.takes("{2}") { player -> ForetellCard(player, it.id, PaymentStrategy.FromPool) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(it, paying = "{1}")
        }
        fact("the cost it names for casting itself from a graveyard") {
            val phoenix = entering(Conditions.SelfZoneCostWasPaid) {
                staticAbility { ability = MayCastSelfFromZones(zones = listOf(Zone.GRAVEYARD), alternativeManaCost = ManaCost.parse("{1}")) }
            }
            you.resolves(phoenix, paying = "{5}")
            you.life shouldBe 20
            you.casts(you.hasInGraveyard(phoenix), paying = "{1}", with = via(AlternativeCostType.SELF_ZONE))
            resolve()
            you.life shouldBe 21
        }
        fact("web-slinging, and the mana value of the creature returned") {
            val returned = you.controls(creature(1, 1, cost = "{3}"), tapped = true)
            you.casts(creature(1, 1, cost = "{5}") {
                webSlinging("{1}")
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castChoice(ChoiceSlot.WEB_SLUNG_RETURNED_MV)))
            }, paying = "{1}", with = via(AlternativeCostType.WEB_SLINGING, costs(returning = listOf(returned)))).also { resolve() }.stats shouldBe (4 to 4)
        }
    }

    section("An additional cost") {
        fact("which of two") {
            val card = instant(text = {
                additionalCost(Costs.additional.Choice(Costs.additional.DiscardCards(1), Costs.additional.PayLife(3), choiceSlot = ChoiceSlot.ADDITIONAL_COST_BRANCH))
            }) { effect = Effects.If(Conditions.CastChoiceIs(ChoiceSlot.ADDITIONAL_COST_BRANCH, "1"), Effects.GainLife(10)) }
            val food = you.holds(bear)
            you.casts(card, with = { copy(additionalCostChoices = mapOf(ChoiceSlot.ADDITIONAL_COST_BRANCH to 0), additionalCostPayment = costs(discarding = listOf(food))) })
            resolve()
            (you.life to food.inGraveyard) shouldBe (20 to true)
            you.casts(card, with = { copy(additionalCostChoices = mapOf(ChoiceSlot.ADDITIONAL_COST_BRANCH to 1)) })
            resolve()
            you.life shouldBe 27
        }
        rule("702.33f", "which of two kickers") {
            val angel = creature(1, 1, cost = "{1}") {
                keywordAbility(KeywordAbility.kicker("{B}"))
                keywordAbility(KeywordAbility.kicker("{R}"))
                for ((life, condition) in listOf(1 to Conditions.WasKicked, 10 to Conditions.WasKickedWithFirstKicker, 100 to Conditions.WasKickedWithSecondKicker)) {
                    triggeredAbility { trigger = Triggers.self.enters(); interveningIf = condition; effect = Effects.GainLife(life) }
                }
            }
            fun kicked(paying: String, vararg kickers: Int): Int {
                val before = you.life
                you.resolves(angel, paying = paying, with = { if (kickers.isEmpty()) this else copy(declaredCostSlot = ChoiceSlot.KICKED, declaredCostIndices = kickers.toSet()) })
                return you.life - before
            }
            listOf(kicked("{1}"), kicked("{1}{B}", 0), kicked("{1}{R}", 1), kicked("{1}{B}{R}", 0, 1)) shouldBe listOf(0, 11, 101, 111)
        }
        fact("a single kicker can require both mana and a discard, measured as the creature enters") {
            val entrant = creature(1, 1, cost = "{1}") {
                keywordAbility(KeywordAbility.kicker("{B}", Costs.additional.DiscardCards(filter = Filter.Creature)))
                replacementEffect(EntersWithAbilities(listOf(Keyword.FLYING), condition = Conditions.WasKicked, selfOnly = true))
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.conditional(
                    Conditions.WasKicked, DynamicAmounts.discardedAsCostTotalManaValue(), Amount.Fixed(0)
                )))
            }
            val plain = you.resolves(entrant)
            (plain.counters() to (plain has Keyword.FLYING)) shouldBe (0 to false)

            val card = you.holds(entrant)
            val fuel = you.holds(creature(2, 2, cost = "{3}{G}"))
            val kick = paying(ChoiceSlot.KICKED, costs = costs(discarding = listOf(fuel)))
            illegal { you.casts(card, paying = "{1}{B}", with = paying(ChoiceSlot.KICKED)) }
            illegal { you.casts(card, paying = "{1}", with = kick) }
            you.casts(card, paying = "{1}{B}", with = kick)
            fuel.inGraveyard shouldBe true
            resolve()
            (card.counters() to (card has Keyword.FLYING)) shouldBe (4 to true)

            // CR 707.10: a copy of the kicked spell keeps the discard that paid for it.
            val original = you.casts(entrant, paying = "{1}{B}",
                with = paying(ChoiceSlot.KICKED, costs = costs(discarding = listOf(you.holds(creature(2, 2, cost = "{2}{G}"))))))
            you.does(original) { Effects.CopyTargetSpell(it) }
            you.tokens.map { it.counters() to (it has Keyword.FLYING) } shouldBe listOf(3 to true)
        }
        fact("a counterspell may target any spell and check the target's kicker at resolution") {
            val creatureSpell = creature(1, 1) { keywordAbility(KeywordAbility.kicker("{1}")) }
            val counter = instant {
                val spell = target(TargetFilter.SpellOnStack)
                effect = Effects.If(Conditions.CastChoiceMade(ChoiceSlot.KICKED, spell), Effects.CounterSpell())
            }
            val plain = you.casts(creatureSpell)
            opponent.resolves(counter, plain)
            plain.onBattlefield shouldBe true
            val kicked = you.casts(creatureSpell, paying = "{1}", with = paying(ChoiceSlot.KICKED))
            opponent.resolves(counter, kicked)
            kicked.inGraveyard shouldBe true
            val offspring = you.casts(creature(1, 1) { keywordAbility(KeywordAbility.offspring("{1}")) },
                paying = "{1}", with = paying(ChoiceSlot.KICKED))
            opponent.resolves(counter, offspring)
            offspring.onBattlefield shouldBe true

            val original = you.casts(creatureSpell, paying = "{1}", with = paying(ChoiceSlot.KICKED))
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it) }, original)
            resolveTop()
            opponent.resolves(counter, obj(state.stack.last()))
            (you.tokens.size to original.onBattlefield) shouldBe (0 to true)
        }
        rule("702.33f", "a counterspell can ask which of its target's two kickers was paid") {
            val spell = creature(1, 1) { for (cost in listOf("{B}", "{R}")) keywordAbility(KeywordAbility.kicker(cost)) }
            val counter = instant {
                val target = target(TargetFilter.SpellOnStack)
                effect = Effects.If(Conditions.CastChoiceMade(ChoiceSlot.SECOND_KICKER, target), Effects.CounterSpell())
            }
            fun survives(paying: String, kicker: Int): Boolean {
                val cast = you.casts(spell, paying = paying, with = { copy(declaredCostSlot = ChoiceSlot.KICKED, declaredCostIndices = setOf(kicker)) })
                opponent.resolves(counter, cast)
                return cast.onBattlefield
            }
            (survives("{B}", 0) to survives("{R}", 1)) shouldBe (true to false)
        }
        fact("a kicked spell requires a distinct second target and keeps the remaining legal target") {
            val spell = instant(text = { keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(Filter.Land))) }) {
                effect = Effects.ReturnToHand(target(TargetFilter.Creature))
                val first = kickerTarget(TargetFilter.Creature)
                val second = kickerTarget(TargetOther(TargetObject(filter = TargetFilter.Creature)))
                kickerEffect = Effects.Sentences(Effects.ReturnToHand(first), Effects.ReturnToHand(second))
            }
            val land = you.controls(land())
            val one = you.controls(bear)
            val two = opponent.controls(bear)
            val kick = paying(ChoiceSlot.KICKED, costs = costs(sacrificing = listOf(land)))
            illegal { you.casts(spell, one, with = kick) }
            illegal { you.casts(spell, one, one, with = kick) }
            you.casts(spell, one, two, with = kick)
            land.inGraveyard shouldBe true
            opponent.does(one) { Effects.Destroy(it) }
            resolve()
            one.inGraveyard shouldBe true
            two.zone shouldBe Zone.HAND
        }
        fact("a kicked spell can increase both the prevention pool and its target limit") {
            val shield = instant(text = { keywordAbility(KeywordAbility.kicker("{1}")) }) {
                target = AnyTarget(count = 1, minCount = 0, optional = true)
                effect = Effects.PreventDamage(amount = Amount.Fixed(1), dividedAmongTargets = true)
                kickerTarget = AnyTarget(count = 3, minCount = 0, optional = true)
                kickerEffect = Effects.PreventDamage(amount = Amount.Fixed(3), dividedAmongTargets = true)
            }
            illegal { you.casts(shield, you, opponent) }
            you.resolves(shield, you, opponent, paying = "{1}") {
                copy(declaredCostSlot = ChoiceSlot.KICKED, damageDistribution = mapOf(you.id to 1, opponent.id to 2))
            }
            for (player in listOf(you, opponent)) you.resolves(damageSpell(3), player)
            (you.life to opponent.life) shouldBe (18 to 19)
        }
        fact("each of two, any number of times") {
            you.resolves(instant("{1}", text = {
                for (cost in listOf("{R}", "{G}")) keywordAbility(KeywordAbility.OptionalAdditionalCost(
                    manaCost = ManaCost.parse(cost), multi = true, displayPrefix = "Additional cost", declaredSlot = ChoiceSlot.ADDITIONAL_COST_PAID))
            }) {
                effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.ADDITIONAL_COST_PAID) * 10 + DynamicAmounts.castChoice(ChoiceSlot.SECOND_ADDITIONAL_COST_PAID))
            }, paying = "{1}{R}{G}{G}", with = { copy(declaredCostSlot = ChoiceSlot.ADDITIONAL_COST_PAID, declaredCostTimes = 3, declaredSecondCostTimes = 2) })
            you.life shouldBe 52 // paid three times, two of them {G}
        }
        rule("702.51c", "the creatures that convoked it") {
            val hands = List(2) { you.controls(bear) }
            you.resolves(creature(1, 1, Keyword.CONVOKE, cost = "{2}") {
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.convokedCreatureCount() * 2))
            }, with = { copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = hands.associate { it.id to ConvokePayment() })) }, paying = "").stats shouldBe (5 to 5)
        }
        fact("the creatures that convoked, and the cards delved for, a spell that never becomes a permanent") {
            val hands = List(2) { you.controls(bear) }
            you.resolves(instant("{2}", text = { keywords(Keyword.CONVOKE) }) { effect = Effects.GainLife(DynamicAmounts.convokedCreatureCount()) },
                paying = "", with = { copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = hands.associate { it.id to ConvokePayment() })) })
            you.life shouldBe 22
            val dug = List(3) { you.hasInGraveyard(bear) }
            you.resolves(instant("{3}", text = { keywords(Keyword.DELVE) }) { effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.DELVED_CARDS)) },
                paying = "", with = { copy(alternativePayment = AlternativePaymentChoice(delvedCards = dug.map { it.id })) })
            you.life shouldBe 25
        }
        fact("both modes if it was blighted for") {
            val strike = instant(text = { additionalCost(Costs.additional.BlightOrPay(blightAmount = 1, alternativeManaCost = "")) }) {
                modal(chooseCount = 2, minChooseCount = 1, chooseAllIfBlightPaid = true) {
                    mode("1") { effect = gainLife(1) }
                    mode("10") { effect = gainLife(10) }
                }
            }
            val bear = you.controls(creature(2, 2))
            you.resolves(strike) { copy(chosenModes = listOf(0)) }
            you.life shouldBe 21
            you.resolves(strike) { copy(chosenModes = listOf(0, 1), additionalCostPayment = costs(blighting = listOf(bear))) }
            you.life shouldBe 32
        }
    }

    section("A promised gift") {
        fun Section.gives(kind: GiftKind, received: Game.() -> Boolean) = rule("702.174a", kind.label) {
            you.resolves(creature(2, 2) { gift(kind) })
            received() shouldBe false
            you.resolves(creature(2, 2) { gift(kind) }) { copy(giftRecipient = opponent.id) }
            received() shouldBe true
        }
        gives(GiftKind.FOOD) { opponent.tokens.any { it in matching(anything.withSubtype(Subtype.FOOD)) } }
        gives(GiftKind.TREASURE) { opponent.tokens.any { it in matching(anything.withSubtype(Subtype.TREASURE)) } }
        gives(GiftKind.TAPPED_FISH) { opponent.tokens.any { it.isTapped && it.stats == 1 to 1 } }
        gives(GiftKind.OCTOPUS) { opponent.tokens.any { it.stats == 8 to 8 } }
        rule("702.174g", "an extra turn") {
            you.resolves(creature(2, 2) { gift(GiftKind.EXTRA_TURN) }) { copy(giftRecipient = opponent.id) }
            val turns = List(3) { advanceToNextTurn(); activePlayer }
            turns shouldBe listOf(opponent, opponent, you)
        }
        rule("702.174b", "promised as an instant is cast, for a better effect") {
            val card = instant { effect = Patterns.Mechanic.giftSpell(GiftKind.FOOD, Mode.noTarget(gainLife(1), "Gain 1 life"), Mode.noTarget(gainLife(5), "Gain 5 life")) }
            you.casts(card) { copy(chosenModes = listOf(1), giftRecipient = opponent.id) }
            resolve()
            (you.life to opponent.tokens.size) shouldBe (25 to 1)
        }
    }
})
