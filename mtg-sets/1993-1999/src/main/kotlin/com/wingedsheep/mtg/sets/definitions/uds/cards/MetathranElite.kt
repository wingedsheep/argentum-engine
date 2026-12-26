package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MetathranElite = card("Metathran Elite") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Metathran Soldier"
    power = 2
    toughness = 3
    oracleText = "This creature can't be blocked as long as it's enchanted."

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Creature.enchanted())
        ability = CantBeBlocked()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Jim Nelson"
        flavorText = "If the eyes are windows to the soul, their souls are not of this world."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa941f17-1b81-4017-90ae-4466eba8da2f.jpg?1783946078"
        ruling("2005-08-01", "Being “enchanted” means there is an Aura on it.")
    }
}
