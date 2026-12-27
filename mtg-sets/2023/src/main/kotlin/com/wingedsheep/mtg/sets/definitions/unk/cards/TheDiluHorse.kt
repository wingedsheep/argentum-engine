package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheDiluHorse = card("The Dilu Horse") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Horse"
    power = 2
    toughness = 2
    oracleText = "Horsemanship (This creature can't be blocked except by creatures with horsemanship.)\n" +
        "Commanders you control have horsemanship.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywords(Keyword.HORSEMANSHIP, Keyword.PARTNER)

    staticAbility {
        ability = GrantKeyword(Keyword.HORSEMANSHIP, GroupFilter(GameObjectFilter.Permanent.commander().youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20230739"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1caaf2d-b0f1-4733-8dc5-2540af3a809e.jpg?1783915756"
    }
}
