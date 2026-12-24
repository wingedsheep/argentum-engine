package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NamoraTheSeaQueen = card("Namora, the Sea Queen") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Mutant Merfolk Hero"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Power-up — {5}{U}: Put a +1/+1 counter on Namora. Create two 1/1 blue Merfolk creature tokens. " +
        "(Activate each power-up ability only once. Reduce the cost by her mana cost if she entered this " +
        "turn.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{5}{U}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Merfolk"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/7/f/7f7a4f95-f12b-4c28-a6f7-f3c64364abba.jpg?1783902797"
        )
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "632"
        artist = "Mateus Manhanini"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9a469c4-2cbd-47d4-af42-6bfce60a5f0e.jpg?1783903070"
    }
}
