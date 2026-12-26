package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Renounce = card("Renounce") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Sacrifice any number of permanents. You gain 2 life for each permanent sacrificed this way."

    spell {
        effect = Effects.SacrificeAnyNumber(GameObjectFilter.Permanent) then
            Effects.GainLife(DynamicAmounts.permanentsSacrificedThisWay() * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Carl Critchlow"
        flavorText = "Gerrard offered no defense to Orim's condemnation; the mission was under his command, and he was responsible."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bb2bfb9-cc4a-4d33-99f9-17db4d9fc718.jpg?1783945974"
        ruling("2004-10-04", "You choose what to sacrifice on resolution.")
    }
}
