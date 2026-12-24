package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FamiliarGround = card("Familiar Ground") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Each creature you control can't be blocked by more than one creature."

    staticAbility {
        ability = CantBeBlockedByMoreThan(maxBlockers = 1, filter = GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Jeff Miracola"
        flavorText = "\"I'd rather fight on foreign soil. That way, if I lose I can blame it on the terrain.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f993f517-999f-4ee6-8ffb-946bffdcf7fe.jpg?1783946721"
        ruling("2004-10-04", "When combined with an effect that reads “Each creature you control can’t be blocked except by two or more creatures,” none of your creatures can be blocked.")
    }
}
