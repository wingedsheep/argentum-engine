package com.wingedsheep.rules.vocabulary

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

/** "That much" and "that many": the numbers an effect takes from the event that set it off, or from its own costs and targets. */
class ThatMuchTest : RulesTest({
    val bear = creature(2, 2)

    /** After [event], an ability that triggers on it has gained you [expected] life, "life equal to [amount]". */
    fun Section.thatMuch(words: String, trigger: TriggerSpec, amount: Amount, expected: Int, event: Game.() -> Unit) = fact(words) {
        you.controls(enchantment { triggeredAbility { this.trigger = trigger; effect = Effects.GainLife(amount) } })
        event()
        resolve()
        you.life shouldBe 20 + expected
    }

    section("A spell that was cast") {
        val casting = Triggers.you.casts()
        thatMuch("its mana value", casting, DynamicAmounts.triggeringSpellManaValue(), 3) { you.casts(bearFor("{2}{G}")) }
        thatMuch("the colors of mana spent on it", casting, DynamicAmounts.colorsSpentOnTriggeringSpell(), 2) { you.casts(bearFor("{3}"), paying = "{R}{R}{G}") }
        thatMuch("the modes chosen for it", casting, DynamicAmounts.modesChosenOnTriggeringSpell(), 2) {
            you.casts(instant { modal(chooseCount = 2) { repeat(3) { mode("Nothing $it", Effects.Nothing) } } }) { copy(chosenModes = listOf(0, 2)) }
        }
        thatMuch("the times it was kicked", casting, DynamicAmounts.timesTriggeringSpellWasKicked(), 2) {
            you.casts(instant(text = { keywordAbility(KeywordAbility.multikicker("{1}")) }) { effect = Effects.Nothing }, paying = "{2}", with = paying(ChoiceSlot.KICKED, times = 2))
        }
    }

    section("Something that happened") {
        fact("the mana produced") {
            you.activates(you.controls(land {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(2) }
                triggeredAbility { trigger = Triggers.self.manaAbilityResolves(); effect = Effects.GainLife(DynamicAmounts.triggerManaProduced()) }
            }))
            resolve()
            you.life shouldBe 22
        }
        thatMuch("the value discovered", Triggers.you.discovers(), DynamicAmounts.triggerDiscoverValue(), 4) {
            you.does(Effects.Discover(4))
            while (decision != null) if (decision is YesNoDecision) no() else choose()
        }
        thatMuch("the cards scried to the bottom", Triggers.you.scries(), DynamicAmounts.triggerScryBottomCount(), 1) {
            you.does(Effects.Scry(2))
            choose(obj(state.getLibrary(you.id).first()))
            while (decision != null) choose()
        }
        thatMuch("the counters removed", Triggers.a().losesCounters(CounterType.CHARGE), DynamicAmounts.triggerCountersRemoved(), 2) {
            you.does(you.controls(artifact()).withCounters(CounterType.CHARGE, 3)) { Effects.RemoveCounters(CounterType.CHARGE, 2, it) }
        }
        thatMuch("the toughness of the creature dealt damage", Triggers.a().dealsDamage(Recipient.AnyCreature), DynamicAmounts.triggerRecipientToughness(), 5) {
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(1, target(TargetFilter.Creature)) } }), opponent.controls(creature(1, 5)))
        }
        thatMuch("the counters on a creature that died", Triggers.a(Filter.Creature).dies(), DynamicAmounts.lastKnownCounterCount(), 3) {
            you.does(you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2).withCounters(CounterType.SHIELD, 1)) { Effects.SacrificeTarget(it) }
        }
        thatMuch("the toughness of a creature that died, as it last was", Triggers.a(Filter.Creature).dies(), DynamicAmounts.triggeringToughness(), 6) {
            val victim = you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.resolves(aura { staticAbility { ability = ModifyStats(0, 3) } }, victim)
            you.does(victim) { Effects.Destroy(it) }
        }
        thatMuch("the total power of the creatures that died", Triggers.oneOrMore(Filter.Creature).die(), DynamicAmounts.diedBatchTotalPower(), 5) {
            you.controls(bear); you.controls(creature(3, 3))
            you.does(Effects.DestroyAll(Filter.Creature))
        }
        fact("the highest die") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.rollsDice(); effect = Effects.GainLife(DynamicAmounts.triggerHighestDieResult()) } })
            you.does(Effects.RollDice(DynamicAmounts.fixed(2), sides = 6))
            resolve()
            (you.life - 20 in 1..6) shouldBe true
        }
    }

    section("Damage that would be dealt") {
        fact("the damage prevented") {
            val foe = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(foe)
            you.does(foe) { Effects.PreventDamage(target = it, direction = PreventionDirection.FromTarget, nextInstanceOnly = true, onPrevented = Effects.GainLife(DynamicAmounts.preventedDamage())) }
            combatDamage()
            you.life shouldBe 23
        }
        fact("the damage replaced") {
            val hydra = you.controls(creature(1, 1) {
                replacementEffect(ReplaceDamageWith(
                    Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.wouldBeDamage(), EffectTarget.Self),
                    appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
                ))
            })
            opponent.resolves(damageSpell(4), hydra)
            hydra.stats shouldBe (5 to 5)
        }
    }

    section("The spell's own costs and targets") {
        fun gaining(amount: Amount, text: CardBuilder.() -> Unit) = instant(text = text) { effect = Effects.GainLife(amount) }
        fact("the cards exiled to cast it") {
            val food = List(3) { you.hasInGraveyard(bear) }
            you.casts(gaining(DynamicAmounts.additionalCostExiledCount()) {
                additionalCost(Costs.additional.ExileVariableCards(minCount = 0, filter = anything, fromZone = CostZone.GRAVEYARD))
            }, with = { copy(additionalCostPayment = costs(exiling = food)) })
            resolve()
            you.life shouldBe 23
        }
        fact("the permanents tapped to cast it") {
            val hands = List(2) { you.controls(bear) }
            you.casts(gaining(DynamicAmounts.permanentsTappedAsCost()) { additionalCost(Costs.additional.TapPermanentsVariable()) }, with = { copy(additionalCostPayment = costs(choosing = hands)) })
            resolve()
            you.life shouldBe 22
        }
        fact("the mana value of the cards discarded to cast it") {
            val cards = listOf(you.holds(bearFor("{3}")), you.holds(bearFor("{1}")))
            you.casts(gaining(DynamicAmounts.discardedAsCostTotalManaValue()) { additionalCost(Costs.additional.DiscardVariableCards()) }, x = 2, with = { copy(additionalCostPayment = costs(discarding = cards)) })
            resolve()
            you.life shouldBe 24
        }
        fact("its targets") {
            val targets = List(2) { opponent.controls(bear) }
            you.casts(instant { targets(TargetFilter.Creature, count = 2); effect = Effects.GainLife(DynamicAmounts.targetCount()) }, *targets.toTypedArray())
            resolve()
            you.life shouldBe 22
        }
    }

    section("The cards exiled with it") {
        fact("how many, and of how many types") {
            val jar = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val card = target(TargetFilter(anything, zone = Zone.GRAVEYARD)); effect = Effects.ExileLinkedToSource(card) }
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(DynamicAmounts.linkedExileCardCount() * 10 + DynamicAmounts.linkedExileDistinctCardTypeCount()) }
            })
            listOf(bear, bear, artifact()).forEach { you.activates(jar, you.hasInGraveyard(it)); resolve() }
            you.activates(jar, index = 1)
            resolve()
            you.life shouldBe 52
        }
        rule("607.3", "their total power, when there are several") {
            val jar = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val card = target(TargetFilter(anything, zone = Zone.GRAVEYARD)); effect = Effects.ExileLinkedToSource(card) }
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(DynamicAmounts.linkedExileTotalPower()) }
            })
            you.hasInExile(creature(5, 5))
            listOf(bear, creature(3, 3)).forEach { you.activates(jar, you.hasInGraveyard(it)); resolve() }
            you.activates(jar, index = 1)
            resolve()
            you.life shouldBe 25
        }
        fact("the greatest mana value noted this turn") {
            val sergeant = you.controls(creature(0, 5) { dynamicPower(DynamicAmounts.highestExiledManaValueNoted()) })
            sergeant.power shouldBe 0
            listOf("{2}", "{4}", "{1}").forEach { cost -> you.does(you.hasInGraveyard(artifact(cost))) { Effects.Exile(it) } }
            sergeant.power shouldBe 4
            val faceDown = you.holds(creature(1, 1, cost = "{6}") { keywordAbility(KeywordAbility.foretell("{1}")) })
            you.takes("{2}") { ForetellCard(it, faceDown.id, PaymentStrategy.FromPool) }
            sergeant.power shouldBe 4
            you.does(sergeant) { Effects.Move(it, Zone.HAND) }
            you.resolves(sergeant)
            sergeant.power shouldBe 0 // it is a new object
            advanceToNextTurn()
            sergeant.power shouldBe 0
        }
    }
})

private fun bearFor(cost: String) = creature(2, 2, cost = cost)
