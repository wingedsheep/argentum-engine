package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDrawWith

val ObstinateFamiliar = card("Obstinate Familiar") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 1
    toughness = 1
    oracleText = "If you would draw a card, you may skip that draw instead."

    replacementEffect(ReplaceDrawWith(
        replacementEffect = Effects.Composite(emptyList(), descriptionOverride = "skip that draw"),
        optional = true
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "210"
        artist = "Terese Nielsen"
        flavorText = "\"Lizards make excellent familiars. They never know when they've lost.\"\n—Matoc, lavamancer"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88468a76-1f64-4189-bbb8-7c333181d57c.jpg?1783945225"
    }
}
