package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinChampion = card("Goblin Champion") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 0
    toughness = 1
    oracleText = "Haste\n" +
        "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"

    keywords(Keyword.HASTE, Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Kev Walker"
        flavorText = "The stories of his heroics are inspiring, though none of them are remotely true."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9543660a-6797-4719-bbe7-ff6e40709599.jpg?1783933112"
        ruling("2019-06-14", "A creature attacks alone if it’s the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, exalted won’t trigger if you attack with multiple creatures and all but one of them are removed from combat.")
    }
}
