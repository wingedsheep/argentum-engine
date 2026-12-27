package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinBrawler = card("Goblin Brawler") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "This creature can't be equipped."

    keywords(Keyword.FIRST_STRIKE)

    flags(AbilityFlag.CANT_BE_EQUIPPED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Heather Hudson"
        flavorText = "Perhaps he shuns technology. Perhaps he appreciates nature. Perhaps he doesn't know the difference."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6586c04-f92d-4c3f-8b03-59e5ef158ed4.jpg?1783944396"
        ruling("2004-12-01", "You can activate an equip ability that targets Goblin Brawler, but the Equipment will fail to move onto it.")
    }
}
