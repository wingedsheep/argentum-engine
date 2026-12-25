package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RampagingWarMammoth = card("Rampaging War Mammoth") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elephant"
    power = 9
    toughness = 7
    oracleText = "Trample\n" +
        "Cycling {X}{2}{R} ({X}{2}{R}, Discard this card: Draw a card.)\n" +
        "When you cycle this card, destroy up to X target artifacts."

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.cycling("{X}{2}{R}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        target = TargetObject(optional = true, filter = TargetFilter.Artifact, dynamicMaxCount = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Simon Dominic"
        flavorText = "The Mûmakil of Harad were great beasts, like moving houses, capable of dragging huge towers and engines to war."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc13dbf0-c0ff-4c76-96c6-d3ee88ab2fce.jpg?1783916027"
        ruling("2023-06-16", "You can choose 0 as the value of X in Rampaging War Mammoth's cycling cost. In that case, its triggered ability won't have any targets and won't destroy any artifacts.")
        ruling("2023-06-16", "You can cycle a card even if it has a triggered ability from cycling that won't have a legal target. This is because the cycling ability and the triggered ability are separate. This also means that if either ability is countered, the other ability will still resolve.")
        ruling("2023-06-16", "Triggered abilities from cycling a card and the cycling ability itself aren't spells. Effects that interact with spells (such as Saruman's Trickery) won't affect them.")
        ruling("2023-06-16", "Some cards with cycling have an ability that triggers when you cycle them, and some cards have an ability that triggers whenever you cycle any card. These triggered abilities resolve before you draw from the cycling ability.")
    }
}
