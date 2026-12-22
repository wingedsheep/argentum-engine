package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val SquanderedResources = card("Squandered Resources") {
    manaCost = "{B}{G}"
    colorIdentity = "BG"
    typeLine = "Enchantment"
    oracleText = "Sacrifice a land: Add one mana of any type the sacrificed land could produce."

    activatedAbility {
        manaAbility = true
        cost = Costs.Sacrifice(GameObjectFilter.Land)
        effect = Effects.AddManaOfChoice(ManaColorSet.SacrificedLand(includeColorless = true))
        description = "Sacrifice a land: Add one mana of any type the sacrificed land could produce."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Romas Kukalis"
        flavorText = "\"He traded sand for skins, skins for gold, gold for life. In the end, he traded life for sand.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcddbea7-3025-47b1-a597-2d2b2711fb81.jpg?1783946976"
        ruling("2004-10-04", "Can sacrifice a land which can’t produce mana, but you don’t get any mana from this ability.")
    }
}
