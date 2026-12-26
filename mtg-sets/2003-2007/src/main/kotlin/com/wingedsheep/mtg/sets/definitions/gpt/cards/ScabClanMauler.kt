package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ScabClanMauler = card("Scab-Clan Mauler") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Human Berserker"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with two +1/+1 counters on it.)\n" +
        "Trample"

    replacementEffect(Patterns.Mechanic.bloodthirst(2))
    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Liam Sharp"
        flavorText = "They inflict pain to forget their own and break foes to feel whole."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93e040a6-9e10-4528-8ee1-ef3a00e93cbc.jpg"
    }
}
