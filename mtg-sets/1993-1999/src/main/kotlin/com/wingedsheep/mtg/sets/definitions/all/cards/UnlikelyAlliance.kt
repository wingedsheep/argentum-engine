package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val UnlikelyAlliance = card("Unlikely Alliance") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}{W}: Target nonattacking, nonblocking creature gets +0/+2 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val creature = target(TargetFilter.Creature
            .withStatePredicate(StatePredicate.Not(StatePredicate.IsAttacking))
            .withStatePredicate(StatePredicate.Not(StatePredicate.IsBlocking)))
        effect = Effects.ModifyStats(0, 2, creature)
        description = "{1}{W}: Target nonattacking, nonblocking creature gets +0/+2 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Phil Foglio"
        flavorText = "\"Strange alliances are alliances still, and provide the same protection.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c14d2c73-1934-4504-bbfb-62ba82e0a0e3.jpg?1783947199"
        ruling("2004-10-04", "The bonus is not lost if the creature later becomes an attacker or blocker. The limitation is just there to prevent the effect from being used late in an attack.")
    }
}
