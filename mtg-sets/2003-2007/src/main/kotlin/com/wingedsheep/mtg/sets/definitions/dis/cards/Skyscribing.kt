package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val Skyscribing = card("Skyscribing") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player draws X cards.\n" +
        "Forecast — {2}{U}, Reveal this card from your hand: Each player draws a card. (Activate only " +
        "during your upkeep and only once each turn.)"

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(DynamicAmounts.xValue()))
    }

    forecast("{2}{U}") {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1))
        description = "Forecast — {2}{U}, Reveal this card from your hand: Each player draws a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fa63967-5422-4db5-9dba-8ab6f9b18d60.jpg?1783943437"
    }
}
