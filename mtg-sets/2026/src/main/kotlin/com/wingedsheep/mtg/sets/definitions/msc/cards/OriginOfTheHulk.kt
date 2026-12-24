package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OriginOfTheHulk = card("Origin of the Hulk") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create a 1/1 green and white Citizen creature token.\n" +
        "II — Put two +1/+1 counters on target creature you control.\n" +
        "III — Target creature you control gets +3/+3 and gains trample until end of turn."

    sagaChapter(1) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Citizen"),
            colors = setOf(Color.GREEN, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/f/8/f801903a-5db6-4566-ad33-2c1de8ac4287.jpg?1793363573"
        )
    }

    sagaChapter(2) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
    }

    sagaChapter(3) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(3, 3, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "728"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e93e473-b08a-43da-aa12-f86818e24a10.jpg?1784182936"
    }
}
