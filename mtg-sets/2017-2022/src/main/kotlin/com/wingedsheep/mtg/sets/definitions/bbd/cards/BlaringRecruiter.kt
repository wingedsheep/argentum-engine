package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity

val BlaringRecruiter = card("Blaring Recruiter") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elf Warrior"
    power = 2
    toughness = 2
    oracleText = "Partner with Blaring Captain (When this creature enters, target player may put Blaring Captain into their hand from their library, then shuffle.)\n" +
        "{2}{W}: Create a 1/1 white Warrior creature token."

    partnerWith("Blaring Captain")

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        effect = Effects.CreateToken(
            count = 1,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Warrior"),
            imageUri = "https://cards.scryfall.io/normal/front/d/3/d36e3c0e-a759-4adc-aa2f-61b13c0f786d.jpg"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/959bb0f1-0af3-4070-9303-684a07edfcfa.jpg?1783934877"
        ruling("2018-06-08", "“Partner with [name]” represents two abilities. The first is a triggered ability: “When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.”")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren’t included in the ability’s reminder text.")
        ruling("2018-06-08", "A nonlegendary creature can’t be your commander, even if it has a “partner with” ability.")
    }
}
