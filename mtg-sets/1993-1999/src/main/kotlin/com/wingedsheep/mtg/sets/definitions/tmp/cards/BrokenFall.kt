package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BrokenFall = card("Broken Fall") {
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
        rarity = Rarity.COMMON
        collectorNumber = "216"
        artist = "Zina Saunders"
        flavorText = "\"I think I used up all my good luck and all my bad luck in the same fall.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d43f5349-a3f8-492d-a835-24a9f948741c.jpg?1783946620"
    }
}
