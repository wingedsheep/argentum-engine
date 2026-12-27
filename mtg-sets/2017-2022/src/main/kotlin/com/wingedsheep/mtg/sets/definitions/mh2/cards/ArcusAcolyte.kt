package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcusAcolyte = card("Arcus Acolyte") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Human Cleric Archer"
    power = 2
    toughness = 2
    oracleText = "Reach, lifelink\n" +
        "Outlast {G/W} ({G/W}, {T}: Put a +1/+1 counter on this creature. Outlast only as a sorcery.)\n" +
        "Each other creature you control without a +1/+1 counter on it has outlast {G/W}."

    keywords(Keyword.REACH, Keyword.LIFELINK)

    val outlast = grantedActivatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/W}"), Costs.Tap)
        timing = TimingRule.SorcerySpeed
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G/W}"), Costs.Tap)
        timing = TimingRule.SorcerySpeed
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = outlast,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withoutCounter(CounterType.PLUS_ONE_PLUS_ONE), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "185"
        artist = "Volkan Baǵa"
        flavorText = "\"Archery requires holding an enormous amount of tension and making it look effortless.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8546eaa-1e64-4e70-b6a5-85892bab8c47.jpg?1783926822"
    }
}
