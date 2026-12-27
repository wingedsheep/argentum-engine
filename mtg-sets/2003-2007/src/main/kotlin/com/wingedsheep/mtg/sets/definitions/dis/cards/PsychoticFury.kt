package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PsychoticFury = card("Psychotic Fury") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target multicolored creature gains double strike until end of turn.\n" +
        "Draw a card."

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature and GameObjectFilter.Multicolored))
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Kev Walker"
        flavorText = "\"Rage, my servants. Our ancient power is renewed in blood.\"\n—Rakdos"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f626c70-1ede-4b00-bd95-d6ee26371131.jpg?1783943419"
    }
}
