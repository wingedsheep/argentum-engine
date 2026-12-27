package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AangSDefense = card("Aang's Defense") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target blocking creature you control gets +2/+2 until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.blocking().youControl()))
        effect = Effects.ModifyStats(2, 2, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "211"
        artist = "Jo Cordisco"
        flavorText = "\"I guess you've never fought an Airbender before.\"\n—Aang"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/642e1b90-c240-44fe-82b2-7522026224ae.jpg?1783904788"
    }
}
