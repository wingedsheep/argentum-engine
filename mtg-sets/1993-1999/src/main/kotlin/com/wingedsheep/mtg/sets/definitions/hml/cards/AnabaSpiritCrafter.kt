package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AnabaSpiritCrafter = card("Anaba Spirit Crafter") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Shaman"
    power = 1
    toughness = 3
    oracleText = "Minotaur creatures get +1/+0."

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.MINOTAUR)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Anson Maddocks"
        flavorText = "\"The Spirit Crafters sing of all our people. They sing of those lost, of those found, and of those who are yet to be.\"\n—Onatah, Anaba Shaman"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9aaabc2-1dab-4f9c-8ed3-60bc1aa995ba.jpg?1783947285"
        ruling("2009-10-01", "Anaba Spirit Crafter’s ability affects all Minotaurs, including Anaba Spirit Crafter itself.")
    }
}
