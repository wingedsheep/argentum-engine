package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Umbra Stalker
 * {4}{B}{B}{B}
 * Creature — Elemental
 * Power/toughness: star / star
 *
 * Chroma — Umbra Stalker's power and toughness are each equal to the number of black mana symbols
 * in the mana costs of cards in your graveyard.
 *
 * A characteristic-defining ability: one chroma count over your graveyard feeds both base power
 * and toughness. `sumManaSymbols(BLACK)` sums each card's printed black pips (hybrid counts),
 * so the Stalker counts its own three when it is in the graveyard.
 */
val UmbraStalker = card("Umbra Stalker") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental"
    dynamicStats(
        DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).sumManaSymbols(Color.BLACK),
    )
    oracleText = "Chroma — Umbra Stalker's power and toughness are each equal to the number of " +
        "black mana symbols in the mana costs of cards in your graveyard."

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1efdd70a-5a84-48a5-82bf-ba29fda097c0.jpg?1783942685"

        ruling("2008-08-01", "This is a characteristic-defining ability, which means it functions in all zones. You include the symbols in the Stalker's own mana cost if you need to determine its power and/or toughness while it's in the graveyard.")
        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
    }
}
