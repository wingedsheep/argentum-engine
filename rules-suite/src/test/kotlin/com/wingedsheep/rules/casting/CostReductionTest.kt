package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.AlternativeCostType.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe
import com.wingedsheep.sdk.scripting.effects.*

/** Keywords and effects that make a spell cheaper, or pay for it with something other than mana. */
class CostReductionTest : RulesTest({

    keyword(Keyword.CONVOKE) {
        rule("702.51a", "each creature tapped pays for {1} or one mana of its color") {
            val white = you.controls(creature(1, 1, cost = "{W}"), summoningSick = true)
            val blue = you.controls(creature(1, 1, cost = "{U}"))
            you.casts(creature(4, 4, Keyword.CONVOKE, cost = "{2}{W}"), paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(
                    white.id to ConvokePayment(Color.WHITE), blue.id to ConvokePayment(),
                )))
            }
            (white.isTapped to blue.isTapped) shouldBe (true to true)
        }
    }

    keyword(Keyword.DELVE) {
        rule("702.66a", "each card exiled from your graveyard pays for {1}, but never for colored mana") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            val demon = creature(5, 5, Keyword.DELVE, cost = "{2}{B}")
            illegal {
                you.casts(demon) { copy(alternativePayment = AlternativePaymentChoice(delvedCards = cards.map { it.id })) }
            }
            you.casts(demon, paying = "{B}") {
                copy(alternativePayment = AlternativePaymentChoice(delvedCards = cards.take(2).map { it.id }))
            }
            you.exile.size shouldBe 2
        }
    }

    keyword(Keyword.IMPROVISE) {
        rule("702.126a", "each artifact tapped pays for {1}") {
            val trinkets = List(2) { you.controls(artifact()) }
            you.casts(creature(4, 4, Keyword.IMPROVISE, cost = "{3}"), paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(
                    tapForGenericPermanents = trinkets.map { it.id }.toSet()
                ))
            }
            trinkets.map { it.isTapped } shouldBe listOf(true, true)
        }
    }

    keyword(Keyword.AFFINITY) {
        rule("702.41a", "costs {1} less for each matching permanent you control, down to its colored mana") {
            repeat(3) { you.controls(artifact()) }
            opponent.controls(artifact())
            val enforcer = creature(4, 4, cost = "{5}{U}") { keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT)) }
            you.casts(enforcer, paying = "{2}{U}")
        }
        rule("702.41a", "or permanent of a subtype") {
            repeat(2) { you.controls(creature(1, 1, type = "Creature — Elf")) }
            you.casts(creature(4, 4, cost = "{5}") { keywordAbility(KeywordAbility.AffinityForSubtype(Subtype.ELF)) }, paying = "{3}")
        }
    }

    keyword(Keyword.VIVID) {
        rule("207.2c", "costs {1} less for each color among permanents you control") {
            you.controls(creature(1, 1, cost = "{W}{U}"))
            you.controls(creature(1, 1, cost = "{U}"))
            you.casts(creature(4, 4, cost = "{5}") { vividCostReduction() }, paying = "{3}")
        }
    }

    section("Cost modification") {
        fun modifier(change: CostModification) =
            static(ModifySpellCost(SpellCostTarget.YouCast(GameObjectFilter.Creature), change))

        rule("601.2f", "increases apply before reductions, and reductions stop at the colored part") {
            you.controls(modifier(CostModification.ReduceGeneric(3)))
            you.controls(modifier(CostModification.IncreaseGeneric(1)))
            you.resolves(creature(2, 2, cost = "{4}{G}"), paying = "{2}{G}")
            you.casts(creature(2, 2, cost = "{1}{G}"), paying = "{G}")
        }
        rule("118.9c", "an alternative cost is modified too, and the mana value stays the printed one") {
            you.controls(modifier(CostModification.IncreaseGeneric(2)))
            val raider = you.casts(creature(3, 1, cost = "{5}") { dash = "{1}" }, paying = "{3}", with = via(DASH))
            raider.printed.manaCost.cmc shouldBe 5
        }
    }

    keyword(Keyword.SUNBURST) {
        rule("702.44a", "enters with a counter for each color of mana spent: +1/+1 on a creature, charge otherwise") {
            val creature = you.resolves(creature(1, 1, Keyword.SUNBURST, cost = "{3}"), paying = "{W}{U}{1}")
            creature.stats shouldBe (3 to 3)
            val prism = you.resolves(artifact("{2}") { keywords(Keyword.SUNBURST) }, paying = "{B}{R}")
            prism.counters(CounterType.CHARGE) shouldBe 2
        }
        rule("702.44a", "charge counters even if an effect makes it a creature as it enters") {
            val artifacts = GroupFilter(GameObjectFilter.Artifact)
            you.controls(static(CompositeStaticAbility(listOf(GrantCardType("CREATURE", artifacts), SetBasePowerToughnessStatic(3, 3, artifacts)))))
            val prism = you.resolves(artifact("{2}") { keywords(Keyword.SUNBURST) }, paying = "{B}{R}")
            (prism.counters(CounterType.CHARGE) to prism.counters(CounterType.PLUS_ONE_PLUS_ONE)) shouldBe (2 to 0)
            prism.stats shouldBe (3 to 3)
        }
        rule("614.12", "but not if it enters without its abilities") {
            you.controls(static(LoseAllAbilities(GroupFilter.AllCreatures)))
            you.resolves(creature(1, 1, Keyword.SUNBURST, cost = "{3}"), paying = "{W}{U}{1}").stats shouldBe (1 to 1)
        }
        rule("702.44b", "but not if it isn't cast") {
            you.controls(creature(1, 1, Keyword.SUNBURST, cost = "{3}")).stats shouldBe (1 to 1)
            val card = you.hasInGraveyard(creature(1, 1, Keyword.SUNBURST, cost = "{3}"))
            you.does(card) { Effects.Move(it, Zone.BATTLEFIELD) }
            card.stats shouldBe (1 to 1)
        }
    }
})
