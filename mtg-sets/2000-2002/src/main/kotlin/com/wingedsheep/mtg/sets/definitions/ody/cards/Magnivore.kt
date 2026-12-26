package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Magnivore = card("Magnivore") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lhurgoyf"
    oracleText = "Haste (This creature can attack and {T} as soon as it comes under your control.)\n" +
        "Magnivore's power and toughness are each equal to the number of sorcery cards in all graveyards."

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Sorcery))

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/200fa50d-5a54-47eb-a123-29c4fb55ebee.jpg?1783945227"
    }
}
