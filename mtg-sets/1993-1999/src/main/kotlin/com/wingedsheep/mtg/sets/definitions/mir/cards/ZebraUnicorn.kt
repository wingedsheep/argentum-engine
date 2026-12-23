package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ZebraUnicorn = card("Zebra Unicorn") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Unicorn"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals damage, you gain that much life."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "290"
        artist = "Margaret Organ-Kean"
        flavorText = "\"I'll capture gentle zebras / for your steeds and fill the stable with every kind of unicorn.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a663ee9d-78f1-4c89-af9e-c788e165fa91.jpg?1783947046"
    }
}
