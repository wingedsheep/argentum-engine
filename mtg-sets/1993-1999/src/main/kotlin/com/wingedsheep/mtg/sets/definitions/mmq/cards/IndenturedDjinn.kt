package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val IndenturedDjinn = card("Indentured Djinn") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature enters, each other player may draw up to three cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.EachOtherPlayer, Effects.DrawUpTo(3))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Val Mayerik"
        flavorText = "It's not always clear who's the master and who's the servant."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dae62ce7-852b-42c6-9cbe-4807d8bf5740.jpg?1783945965"
    }
}
