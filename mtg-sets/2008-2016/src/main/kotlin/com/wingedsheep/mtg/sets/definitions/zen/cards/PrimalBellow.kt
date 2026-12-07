package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Primal Bellow — Zendikar #176
 * {G} · Instant
 *
 * Target creature gets +1/+1 until end of turn for each Forest you control.
 *
 * The Forest count (any land with the Forest subtype, not just basics) is read once as the spell
 * resolves, Nissa, Ascended Animist's shape: a later change in Forests doesn't change the bonus.
 */
val PrimalBellow = card("Primal Bellow") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 until end of turn for each Forest you control."

    spell {
        val creature = target(TargetFilter.Creature)
        val forests = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST)).count()
        effect = Effects.ModifyStats(forests, forests, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "176"
        artist = "Daren Bader"
        flavorText = "\"A might spell can be handy against baloths, giants, kraken, the Roil—or if you lose your " +
            "bearings in the woods.\"\n—Chadir the Navigator"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23b0c6a9-a7c0-4518-8580-653712062265.jpg?1783942132"
    }
}
