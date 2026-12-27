package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InnerCalmOuterStrength = card("Inner Calm, Outer Strength") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "Target creature gets +X/+X until end of turn, where X is the number of cards in your hand."

    spell {
        val creature = target(TargetFilter.Creature)
        val x = DynamicAmounts.cardsInYourHand()
        effect = Effects.ModifyStats(x, x, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Stephen Tappin"
        flavorText = "The ghostly objects around the kami circled faster and faster, creating a dizzying cyclone of motion. When it opened its eyes, it struck."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40f56817-aabf-469c-a82c-37315decc73c.jpg?1783944138"
    }
}
