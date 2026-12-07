package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Lord of Extinction — Alara Reborn #91
 * {3}{B}{G} · Creature — Elemental · * / *
 * Lord of Extinction's power and toughness are each equal to the number of cards in all graveyards.
 *
 * Characteristic-defining P/T (same shape as `nph/cards/SlagFiend.kt`), counting every card —
 * the default `GameObjectFilter.Any` — in each player's graveyard. It works in all zones, so it
 * counts itself while in a graveyard.
 */
val LordOfExtinction = card("Lord of Extinction") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Elemental"
    oracleText = "Lord of Extinction's power and toughness are each equal to the number of cards in all graveyards."

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "91"
        artist = "Izzy"
        flavorText = "The forlorn cries of the dead combine to make its laugh."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbf60d69-fc68-4b23-a9e8-9d310c00a865.jpg?1783942420"
        ruling("2018-12-07", "The ability that defines Lord of Extinction's power and toughness works in all zones, not just the battlefield. If Lord of Extinction is in your graveyard, it will count itself.")
        ruling("2018-12-07", "If an instant or sorcery spell deals damage to Lord of Extinction or lowers its toughness, that spell is put into its owner's graveyard before state-based actions are performed. That card will raise Lord of Extinction's toughness before the game checks to see if it dies.")
    }
}
