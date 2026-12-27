package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

val AshenMonstrosity = card("Ashen Monstrosity") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 7
    toughness = 4
    oracleText = "Haste\n" +
        "This creature attacks each combat if able."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Chris Appelhans"
        flavorText = "There was a dull thunder at the vanguard, then shocked cries in the midst of the column. Moments later, Takada, last of the rearguard, faced the kami alone."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de3218e3-4640-4f73-a52b-f11ea5ea23a9.jpg?1783944193"
    }
}
