package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Chastise = card("Chastise") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target attacking creature. You gain life equal to its power."

    spell {
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.Destroy(attacker) then Effects.GainLife(DynamicAmounts.powerOf(attacker))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1169dab7-8f4c-474d-9289-42765a275376.jpg"
    }
}
