package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PteronGhost = card("Pteron Ghost") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dinosaur Spirit"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Sacrifice this creature: Regenerate target artifact."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Artifact)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Edward P. Beard, Jr."
        flavorText = "Defending to the death isn't always enough."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aff26fc-e6d3-4135-96b9-0da7cb8b6dae.jpg?1783944452"
    }
}
