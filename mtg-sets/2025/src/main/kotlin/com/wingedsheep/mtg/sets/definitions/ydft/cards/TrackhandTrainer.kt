package com.wingedsheep.mtg.sets.definitions.ydft.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TrackhandTrainer = card("Trackhand Trainer") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 1
    toughness = 2
    oracleText = "{3}{U}{U}: Draw a card.\n" +
        "Exhaust — {U}: Conjure a card named Training Grounds onto the battlefield."

    activatedAbility {
        cost = Costs.Mana("{3}{U}{U}")
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        isExhaust = true
        effect = Effects.Conjure("Training Grounds", Zone.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Maxime Minard"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28a718f3-fb8d-433a-95ab-a35a11ee41a0.jpg?1783907504"
    }
}
