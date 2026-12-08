package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Reborn Hope
 * {G}{W}
 * Sorcery
 * Return target multicolored card from your graveyard to your hand.
 */
val RebornHope = card("Reborn Hope") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Sorcery"
    oracleText = "Return target multicolored card from your graveyard to your hand."

    spell {
        val multicolored = target(TargetFilter(GameObjectFilter.Multicolored.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHand(multicolored)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Warren Mahy"
        flavorText = "\"In darkness is kindled the fiercest hope.\"\n—Hadran, sunseeder of Naya"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59038868-6278-4d8c-a107-35aa85b5648f.jpg?1783942425"
    }
}
