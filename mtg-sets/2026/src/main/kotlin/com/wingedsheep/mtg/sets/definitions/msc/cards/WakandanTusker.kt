package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WakandanTusker = card("Wakandan Tusker") {
    manaCost = "{1}{G/W}"
    colorIdentity = "WG"
    typeLine = "Creature — Elephant"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature becomes tapped, you gain 1 life and scry 1. (Look at the top card of your " +
        "library. You may put that card on the bottom.)"

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.GainLife(1) then Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "748"
        artist = "Ioannis Fiore"
        flavorText = "\"Elephants have worn this armor since ancient times, defending Wakanda as bravely as any warrior.\"\n—Zuri, warrior of Wakanda"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c390e05-2f69-45af-9646-eded19d45dd8.jpg?1783903030"
    }
}
