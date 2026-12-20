package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.core.Step

/**
 * Haphazard Bombardment
 * {5}{R}
 * Enchantment
 *
 * When Haphazard Bombardment enters the battlefield, choose four nonenchantment permanents
 * you don't control and put an aim counter on each of them.
 * At the beginning of your end step, if two or more permanents you don't control have an aim
 * counter on them, destroy one of those permanents at random.
 *
 * The choice doesn't target — hexproof doesn't prevent aim counters.
 */
val HaphazardBombardment = card("Haphazard Bombardment") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When Haphazard Bombardment enters the battlefield, choose four nonenchantment permanents you don't control and put an aim counter on each of them.\nAt the beginning of your end step, if two or more permanents you don't control have an aim counter on them, destroy one of those permanents at random."

    // ETB: Choose four nonenchantment permanents you don't control, put aim counters on them
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Nonenchantment.youDontControl()
                )
            )
            val chosen = chooseExactly(
                4,
                from = candidates,
                prompt = "Choose four nonenchantment permanents you don't control",
                useTargetingUI = true
            )
            run(Effects.AddCountersToCollection(chosen, CounterType.AIM))
        }
    }

    // End step: If 2+ permanents you don't control have aim counters, destroy one at random
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            left = DynamicAmounts.battlefield(
                Player.Each,
                GameObjectFilter.Any.withCounter(CounterType.AIM).youDontControl()
            ).count(),
            operator = ComparisonOperator.GTE,
            right = 2
        )
        effect = Effects.Pipeline {
            val aimPermanents = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Any.withCounter(CounterType.AIM).youDontControl()
                )
            )
            val toDestroy = chooseRandom(1, from = aimPermanents)
            destroy(toDestroy)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e558a5bd-e8f9-477f-a514-1bf0708f4e9e.jpg?1562744520"
        ruling("2018-04-27", "The nonenchantment permanents that receive aim counters aren't targeted. Permanents with hexproof can be given an aim counter this way.")
        ruling("2018-04-27", "If one or more of the permanents with aim counters on them have indestructible, select the permanent destroyed at random from among the permanents with aim counters that don't have indestructible.")
    }
}
