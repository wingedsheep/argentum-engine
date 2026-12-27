package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Stratozeppelid = card("Stratozeppelid") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "This creature can block only creatures with flying."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Ittoku"
        flavorText = "The \"Days of Darkness\" mark the stratozeppelids' annual migration, when for five days they blot out the sun and trumpet their passing."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7ccfc49d-2a07-4088-a288-ba7be4da7bc2.jpg"
    }
}
