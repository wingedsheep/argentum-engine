package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MoonlitWake = card("Moonlit Wake") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature dies, you gain 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "\"As long as Rushwood glows, no life is ever truly lost.\"\n—Ta-Karnst, Cho-Arrim healer"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eba9595-6789-4d7a-9e46-8d1f75993b21.jpg?1783945978"
    }
}
