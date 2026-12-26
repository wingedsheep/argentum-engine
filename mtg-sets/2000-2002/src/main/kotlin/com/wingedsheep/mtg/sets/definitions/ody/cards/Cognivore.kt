package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Cognivore = card("Cognivore") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Lhurgoyf"
    oracleText = "Flying\n" +
        "Cognivore's power and toughness are each equal to the number of instant cards in all graveyards."

    keywords(Keyword.FLYING)

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Instant))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7de76ff6-d065-4db1-b28d-4a4ccb1cc0fa.jpg?1783945262"
    }
}
