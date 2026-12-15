package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sophic Centaur — Planar Chaos #139
 * {3}{G} · Creature — Centaur Spellshaper · 1/1 · Uncommon
 *
 * {2}{G}{G}, {T}, Discard a card: You gain 2 life for each card in your hand.
 *
 * The hand is counted on resolution, so the card discarded to pay the cost no longer counts.
 */
val SophicCentaur = card("Sophic Centaur") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{2}{G}{G}, {T}, Discard a card: You gain 2 life for each card in your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}{G}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.GainLife(DynamicAmounts.zone(Player.You, Zone.HAND).count() * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Dan Dos Santos"
        flavorText = "He endures the pain of remembering Krosa as it once was and hopes that a future generation will have need of his memories."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/582cefca-6c11-4df3-8b54-46309dafff4a.jpg?1783943138"
    }
}
