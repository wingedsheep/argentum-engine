package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrackTheEarth = card("Crack the Earth") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery — Arcane"
    oracleText = "Each player sacrifices a permanent of their choice."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, 1, EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "98"
        artist = "Wayne Reynolds"
        flavorText = "\"As the war progressed, the destruction the kami caused became more widespread and less predictable.\"\n—*Observations of the Kami War*"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8ab16152-4617-4deb-b995-195e21f8f485.jpg?1783944191"
    }
}
