package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SilverSeraph = card("Silver Seraph") {
    manaCost = "{5}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Threshold — Other creatures you control get +2/+2 as long as there are seven or more cards in your graveyard."

    keywords(Keyword.FLYING)

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, 2, GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/1465ca9e-a997-4b8c-9677-6c7961f67eba.jpg"
    }
}
