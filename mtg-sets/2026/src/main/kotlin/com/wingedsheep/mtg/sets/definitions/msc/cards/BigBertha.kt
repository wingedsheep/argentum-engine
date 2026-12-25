package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BigBertha = card("Big Bertha") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "Big Bertha enters with X +1/+1 counters on her.\n" +
        "{1}{G}, {T}: Put a +1/+1 counter on Big Bertha."

    keywords(Keyword.VIGILANCE)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "714"
        artist = "Junggeun Yoon"
        flavorText = "\"I've got a body that can stop traffic!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bca1d8ba-69a5-4246-bfb8-150d72206c18.jpg?1783903042"
    }
}
