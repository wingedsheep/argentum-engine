package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.rules.support.Target as Aim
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
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** An effect with an amount of zero, or less, is no event: nothing is there to trigger on or to make more of (CR 107.1b). */
class ZeroTest : RulesTest({

    val plusOne = CounterType.PLUS_ONE_PLUS_ONE
    val opponents = EffectTarget.PlayerRef(Player.EachOpponent)

    val effects: Map<String, (Amount, EffectTarget) -> Effect> = mapOf(
        "damage" to { n, it -> Effects.DealDamage(n, it) },
        "damage to a player" to { n, _ -> Effects.DealDamage(n, EffectTarget.Controller) },
        "life gained" to { n, _ -> Effects.GainLife(n) },
        "life lost" to { n, _ -> Effects.LoseLife(n, opponents) },
        "life drained" to { n, _ -> Effects.DrainLife(n) },
        "cards drawn" to { n, _ -> Effects.DrawCards(n) },
        "cards discarded" to { n, _ -> Effects.Discard(n) },
        "cards milled" to { n, _ -> Patterns.Library.mill(n) },
        "cards scried" to { n, _ -> Effects.Scry(n) },
        "cards surveilled" to { n, _ -> Effects.Surveil(n) },
        "tokens" to { n, _ -> Effects.CreateTreasure(n) },
        "creature tokens" to { n, _ -> CreateTokenEffect(count = n, power = 1, toughness = 1, colors = emptySet(), creatureTypes = setOf("Elf")) },
        "counters" to { n, it -> Effects.AddDynamicCounters(plusOne, n, it) },
        "counters removed" to { n, it -> Effects.RemoveCounters(plusOne, n, it) },
        "counters moved" to { n, it -> Effects.MoveCounters(plusOne, n, it, EffectTarget.Self) },
        "mana of one color" to { n, _ -> Effects.AddMana(Color.RED, n) },
        "colorless mana" to { n, _ -> Effects.AddColorlessMana(n) },
        "mana of several colors" to { n, _ -> Effects.AddDynamicMana(n, setOf(Color.RED, Color.GREEN)) },
        "land drops" to { n, _ -> Effects.PlayAdditionalLands(n) },
        "upkeep steps" to { n, _ -> Effects.AddAdditionalUpkeepSteps(n) },
        "end steps" to { n, _ -> Effects.AddAdditionalEndSteps(n) },
        "prevention" to { n, it -> Effects.PreventNextDamage(n, it) },
        "repeats" to { n, _ -> Effects.Repeat(n, gainLife()) },
    )

    section("No event") {
        for ((what, effect) in effects) rule("107.1b", what) {
            you.controls(enchantment {
                with(Triggers.you) { listOf(isDealtDamage(), gainsLife(), draws(), discards(), mills(), scries(), surveils(), createOneOrMoreTokens()) }.forEach(::countsEach)
                countsEach(Triggers.anOpponent.losesLife())
                with(Triggers.a(Filter.Creature)) { listOf(isDealtDamage(), getsCounters(plusOne), losesCounters(plusOne)) }.forEach(::countsEach)
            })
            you.controls(enchantment {
                listOf(
                    CreateAdditionalToken("Food"), ModifyCounterPlacement(), ModifyLifeGain(multiplier = 1, modifier = 1), ModifyDrawAmount(1),
                    ModifyDamageAmount(1, appliesTo = EventPattern.DamageEvent()), ModifyKeywordActionAmount(EventPattern.ScryEvent(), modifier = 1),
                ).forEach(::replacementEffect)
            })
            val bear = you.controls(creature(2, 5)).withCounters(plusOne, 2)
            val (forest, plains) = List(2) { you.holds(land()) }
            repeat(2) { you.hasOnTopOfLibrary(land()) }
            fun everything() = listOf(battlefield, bear.stats, bear.damage, seats.map { listOf(it.life, it.hand, it.library, it.floatingMana, it.counters(CounterType.ENERGY)) })
            val before = everything()
            for (amount in listOf(Amount.Fixed(0), Amount.Subtract(Amount.Fixed(0), Amount.Fixed(1)))) {
                you.does(bear) { effect(amount, it) }
                (decision to everything()) shouldBe (null to before)
            }
            val turn = state.turnNumber
            you.plays(forest)
            illegal { you.plays(plains) }
            advanceTo(Step.UPKEEP)
            (state.turnNumber - turn) shouldBe 1
        }
    }
})
