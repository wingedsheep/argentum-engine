package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val CadaverousBloom = card("Cadaverous Bloom") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Enchantment"
    oracleText = "Exile a card from your hand: Add {B}{B} or {G}{G}."

    activatedAbility {
        cost = Costs.ExileFromHand()
        effect = Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.BLACK, Color.GREEN)), amount = 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "258"
        artist = "Alan Rabinowitz"
        flavorText = "\"It's filthy work, planting them.\"\n—Kifimbo, Shadow Guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9bef70b-61c7-4df5-b4df-09cd6ab2015c.jpg?1783947054"
    }
}
