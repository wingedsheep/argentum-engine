package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EvasiveManeuvers = card("Evasive Maneuvers") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target blocking creature you control gets +2/+2 until end of turn.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().blocking()))
        effect = Effects.ModifyStats(2, 2, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Evan Shipard"
        flavorText = "\"Hard a-port! Bring us underneath for another volley!\"\n—Commander William Riker"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/547e7238-ed01-462a-8135-08114ada7541.jpg?1785980944"
    }
}
