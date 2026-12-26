package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped

val UphillBattle = card("Uphill Battle") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creatures played by your opponents enter tapped."

    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature,
                to = Zone.BATTLEFIELD
            ),
            playedByOpponent = true
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "222"
        artist = "Pete Venters"
        flavorText = "Cho-Manno knew he had no choice but to ally with Gerrard. If that's what it took to free his people, he'd pay the price."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73fa3455-3ba0-41ad-aefd-40f183aed2a6.jpg?1783945931"
    }
}
