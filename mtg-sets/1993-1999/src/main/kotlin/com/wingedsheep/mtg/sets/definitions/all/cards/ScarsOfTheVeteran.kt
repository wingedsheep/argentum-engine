package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val ScarsOfTheVeteran = card("Scars of the Veteran") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You may exile a white card from your hand rather than pay this spell's mana cost.\n" +
        "Prevent the next 7 damage that would be dealt to any target this turn. If it's a creature, put a " +
        "+0/+1 counter on it for each 1 damage prevented this way at the beginning of the next end step."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 1,
                filter = GameObjectFilter.Any.withColor(Color.WHITE),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.PreventDamage(
            target = recipient,
            amount = DynamicAmounts.fixed(7),
            onPrevented = Effects.If(
                condition = Conditions.TargetMatchesFilter(GameObjectFilter.Creature, recipient),
                then = Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.AddDynamicCounters(
                        CounterType.PLUS_ZERO_PLUS_ONE, DynamicAmounts.preventedDamage(), recipient
                    )
                )
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/632870c3-7c0b-48ad-865d-95f8c4e887d0.jpg?1783947199"
    }
}
