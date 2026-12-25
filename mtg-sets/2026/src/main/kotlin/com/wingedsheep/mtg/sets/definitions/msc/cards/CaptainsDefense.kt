package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CaptainsDefense = card("Captain's Defense") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target blocking creature gets +2/+2 until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.blocking()))
        effect = Effects.ModifyStats(2, 2, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "836"
        artist = "Mark Spears"
        flavorText = "\"You're safe with me!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d4bdbff-3284-4b5b-92b1-f24880269024.jpg?1783902997"
    }
}
