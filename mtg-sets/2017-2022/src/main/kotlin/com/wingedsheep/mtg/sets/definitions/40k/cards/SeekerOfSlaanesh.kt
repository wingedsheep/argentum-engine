package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OpponentsMustAttackYou

val SeekerOfSlaanesh = card("Seeker of Slaanesh") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Allure of Slaanesh — Each opponent must attack with at least one creature each combat if able."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = OpponentsMustAttackYou(anyDefender = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85★"
        artist = "Games Workshop"
        flavorText = "War is a dance. And they're looking for partners."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c32f29e-6e9a-464c-846a-3f60338c166b.jpg?1783920882"
        ruling("2022-10-07", "If a creature isn't able to attack for any reason (such as being tapped as its controller's declare attackers step begins or being affected by \"summoning sickness\"), that creature doesn't have to attack. If no creatures a player controls are able to attack, Seeker of Slaanesh's requirement has no effect during that combat. If there's a cost associated with having a creature attack, its controller isn't forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}
