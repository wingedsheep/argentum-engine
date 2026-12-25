package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OnTheShouldersOfGiants = card("On the Shoulders of Giants") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Historic creatures you control have flying. (Artifacts, legendaries, and Sagas are historic.)"

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl() and GameObjectFilter.Historic))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Nadia Hurianova"
        flavorText = "\"Imagine it: thousands of inhabited planets at our fingertips.\"\n—Zefram Cochrane"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71807912-94e7-4ebd-91ca-d0b00dceae9c.jpg?1793111729"
        ruling("2026-10-07", "A card, spell, or permanent is historic if it has the legendary supertype, the artifact card type, or the Saga subtype. Having two of those qualities doesn't make an object more historic than another or provide an additional bonus—an object either is historic or it isn't.")
    }
}
