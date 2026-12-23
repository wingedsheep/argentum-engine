package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GhoulcallerGisa = card("Ghoulcaller Gisa") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "{B}, {T}, Sacrifice another creature: Create X 2/2 black Zombie creature tokens, where X is the " +
        "sacrificed creature's power."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.CreateToken(
            count = DynamicAmounts.sacrificedPower(),
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            imageUri = "https://cards.scryfall.io/normal/front/0/3/0397aa00-6d82-47d9-bc30-072b722c8b71.jpg?1783938797",
        )
        description = "{B}, {T}, Sacrifice another creature: Create X 2/2 black Zombie creature tokens, " +
            "where X is the sacrificed creature's power."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "23"
        artist = "Karla Ortiz"
        flavorText = "\"Geralf, must you always whine? I agreed to nothing. I'll raise ghouls anytime I wish.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbd9aba4-6db6-417b-8515-5617f0acdc9b.jpg?1783938869"
    }
}
