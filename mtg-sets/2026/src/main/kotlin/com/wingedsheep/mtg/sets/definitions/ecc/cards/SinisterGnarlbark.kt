package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SinisterGnarlbark = card("Sinister Gnarlbark") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Treefolk Warlock"
    power = 0
    toughness = 4
    oracleText = "At the beginning of your end step, draw a card and blight 1. (Put a -1/-1 counter on a creature " +
        "you control.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DrawCards(1) then Patterns.Mechanic.blight(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Olivier Bernard"
        flavorText = "It is accompanied by the agonized squeals of faeries caught in its sap."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/939a4eaa-4d9b-47d1-94a4-fb1e9a95e539.jpg?1783904604"
    }
}
