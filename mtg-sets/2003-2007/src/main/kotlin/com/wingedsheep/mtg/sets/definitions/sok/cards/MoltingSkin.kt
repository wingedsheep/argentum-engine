package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoltingSkin = card("Molting Skin") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Return this enchantment to its owner's hand: Regenerate target creature."

    activatedAbility {
        cost = Costs.ReturnSelfToHand
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Jeremy Jarvis"
        flavorText = "\"We have learned much from the orochi.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0797186-01ae-4de0-b188-7fc3079b2800.jpg?1783944136"
    }
}
