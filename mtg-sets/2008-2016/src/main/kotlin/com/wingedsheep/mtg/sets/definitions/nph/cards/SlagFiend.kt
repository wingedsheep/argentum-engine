package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Slag Fiend
 * {R}
 * Creature — Phyrexian Construct
 * Power and toughness: star / star
 * Slag Fiend's power and toughness are each equal to the number of artifact cards in all graveyards.
 */
val SlagFiend = card("Slag Fiend") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Construct"
    oracleText = "Slag Fiend's power and toughness are each equal to the number of artifact cards in all graveyards."

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Artifact))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0d1ee33-e247-4ada-bb01-518611cd7d00.jpg?1783941305"
    }
}
