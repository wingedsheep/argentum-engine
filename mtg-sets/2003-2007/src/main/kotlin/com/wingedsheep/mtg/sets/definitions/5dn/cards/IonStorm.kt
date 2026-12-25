package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IonStorm = card("Ion Storm") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{1}{R}, Remove a +1/+1 counter or a charge counter from a permanent you control: This enchantment " +
        "deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{R}"),
            Costs.RemoveCounters(allowedTypes = setOf(CounterType.PLUS_ONE_PLUS_ONE, CounterType.CHARGE))
        )
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Michael Sutfin"
        flavorText = "When enough artifacts lie too long in the same place, their magical radiation weakens reality, opening rifts of unpredictable destructive power."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2296acb6-a304-42ab-b26b-5cbe796e72b7.jpg?1783944394"
    }
}
