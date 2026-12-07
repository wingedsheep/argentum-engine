package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Morbid Bloom — Alara Reborn #94
 * {4}{B}{G} · Sorcery
 *
 * Exile target creature card from a graveyard, then create X 1/1 green Saproling creature tokens,
 * where X is the exiled card's toughness.
 *
 * X is the card's toughness "as it last existed in the graveyard" (ruling), so it is frozen with
 * [Effects.StoreNumber] before the exile — a `*` toughness CDA (Lhurgoyf) would read differently
 * once the card has left the graveyard. With its only target gone the spell doesn't resolve.
 */
val MorbidBloom = card("Morbid Bloom") {
    manaCost = "{4}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Exile target creature card from a graveyard, then create X 1/1 green Saproling creature " +
        "tokens, where X is the exiled card's toughness."

    spell {
        val creature = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.StoreNumber("toughness", DynamicAmounts.toughnessOf(creature)) then
            Effects.Move(creature, Zone.EXILE, fromZone = Zone.GRAVEYARD) then
            Effects.CreateToken(
                count = DynamicAmounts.storedNumber("toughness"),
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Saproling")
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Trevor Claxton"
        flavorText = "\"From the damned I make my garden.\"\n—Jorshu of Clan Nel Toth"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/684ebc3a-e3b4-4dee-92ff-4a85556e0571.jpg?1783942421"
        ruling("2009-05-01", "If the targeted card is removed from the graveyard before Morbid Bloom resolves, the spell doesn't resolve. You won't get any Saproling tokens.")
        ruling("2009-05-01", "If a creature card has \"*\" in its toughness, the ability that defines \"*\" works in all zones. The value of X is equal to the toughness of the targeted creature card as it last existed in the graveyard.")
    }
}
