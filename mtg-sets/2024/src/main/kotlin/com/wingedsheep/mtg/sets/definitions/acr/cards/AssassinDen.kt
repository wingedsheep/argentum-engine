package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AssassinDen = card("Assassin Den") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Wall"
    power = 2
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "{3}{U}: Put a +1/+1 counter on target creature you control. It can't be blocked this turn. Activate only as a sorcery."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        timing = TimingRule.SorcerySpeed
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "281"
        artist = "Jurijus Chitrovas"
        flavorText = "The unassuming exterior was the perfect cover for the Brotherhood's operations."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef45be55-42d7-475c-b405-78e856530277.jpg?1783910897"
    }
}
