package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SheHulkAttorneyAtLaw = card("She-Hulk, Attorney-at-Law") {
    manaCost = "{2}{G/W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Gamma Advisor Hero"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "Power-up — {6}{G/W}: Put a +1/+1 counter on She-Hulk. Then double the number of +1/+1 counters on " +
        "each creature you control. (Activate each power-up ability only once. Reduce the cost by her mana " +
        "cost if she entered this turn.)"

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Mana("{6}{G/W}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.IterationEntity))
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "745"
        artist = "Lee Woo-chul"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93a44ea5-a571-4abb-b8fa-14b8224ecaeb.jpg?1783903030"
    }
}
