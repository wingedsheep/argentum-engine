package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VintaraSnapper = card("Vintara Snapper") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Turtle"
    power = 2
    toughness = 2
    oracleText = "This creature has shroud as long as you control no untapped lands. (It can't be the target of " +
        "spells or abilities.)"

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter.source())
        condition = Conditions.Not(Conditions.YouControl(GameObjectFilter.Land.untapped()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Joel Biske"
        flavorText = "\"The snapper is still when all else moves\nAnd strikes when all are dozing.\"\n—*Tales of the Vintara Forest*"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/897edf01-fc6f-4835-b025-c137d921ce09.jpg?1783945770"
    }
}
