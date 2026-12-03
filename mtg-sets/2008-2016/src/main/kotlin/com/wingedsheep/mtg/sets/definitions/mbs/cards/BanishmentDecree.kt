package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Banishment Decree
 * {3}{W}{W}
 * Instant
 * Put target artifact, creature, or enchantment on top of its owner's library.
 */
val BanishmentDecree = card("Banishment Decree") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put target artifact, creature, or enchantment on top of its owner's library."

    spell {
        val permanent = target(TargetFilter.ArtifactCreatureOrEnchantment)
        effect = Effects.Move(permanent, Zone.LIBRARY, ZonePlacement.Top)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "James Ryman"
        flavorText = "\"Unworthy of consecration.\"\n—Axsh, lesser cenobite"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c5f605c-9d16-493e-bc44-0e15bdf8c0bf.jpg"
    }
}
