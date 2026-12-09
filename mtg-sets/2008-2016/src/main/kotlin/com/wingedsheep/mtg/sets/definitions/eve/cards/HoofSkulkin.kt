package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hoof Skulkin
 * {3}
 * Artifact Creature — Scarecrow
 * 2/2
 * {3}: Target green creature gets +1/+1 until end of turn.
 */
val HoofSkulkin = card("Hoof Skulkin") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 2
    toughness = 2
    oracleText = "{3}: Target green creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{3}")
        val creature = target(TargetFilter.Creature.withColor(Color.GREEN))
        effect = Effects.ModifyStats(1, 1, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "169"
        artist = "Joshua Hagler"
        flavorText = "It hunts with the memory of a long lost herd."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea91be37-aca0-484a-ab94-0186073269d2.jpg"
    }
}
