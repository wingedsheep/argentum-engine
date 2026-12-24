package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.sdk.scripting.UntargetableBy
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DenseFoliage = card("Dense Foliage") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures can't be the targets of spells."

    staticAbility {
        ability = CantBeTargetedBy(UntargetableBy.Spells, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Alan Rabinowitz"
        flavorText = "\"Big plants not only good for hidin', but full o' tasty bugs, too.\"\n—Squee, goblin cabin hand"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c60a2035-59cb-426e-b2ae-45d8d6ce0bb8.jpg?1783946721"
    }
}
