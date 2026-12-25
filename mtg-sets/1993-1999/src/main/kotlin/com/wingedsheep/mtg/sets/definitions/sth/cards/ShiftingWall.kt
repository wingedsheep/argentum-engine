package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters

val ShiftingWall = card("Shifting Wall") {
    manaCost = "{X}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 0
    oracleText = "Defender (This creature can't attack.)\n" +
        "This creature enters with X +1/+1 counters on it."

    keywords(Keyword.DEFENDER)

    replacementEffect(EntersWithDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.castX()))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Michael Sutfin"
        flavorText = "\"You'd almost think Volrath doesn't want me here.\"\n—Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49b7a950-bf79-46fa-8b29-b7856b38e0fd.jpg?1783946536"
    }
}
