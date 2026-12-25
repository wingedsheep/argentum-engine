package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ValentinaAllegraDeFontaine = card("Valentina Allegra de Fontaine") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Spy Villain"
    power = 2
    toughness = 3
    oracleText = "Other Villains you control are Heroes in addition to their other types.\n" +
        "{T}: Target Hero you control connives. Activate only as a sorcery. (Draw a card, then discard a " +
        "card. If you discarded a nonland card, put a +1/+1 counter on that creature.)"

    staticAbility {
        ability = GrantSubtype("Hero", GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Villain"), excludeSelf = true))
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype("Hero")))
        effect = Effects.Connive(t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "671"
        artist = "Craig Elliott"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c799fd31-1836-4d46-9778-c358e0c8b9d9.jpg?1783903056"
    }
}
