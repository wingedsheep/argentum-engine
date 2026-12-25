package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NamorScourgeOfTheSeas = card("Namor, Scourge of the Seas") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Mutant Merfolk Villain"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Each other Merfolk you control with a +1/+1 counter on it has flying.\n" +
        "At the beginning of combat on your turn, target creature you control connives. (Draw a card, then " +
        "discard a card. If you discarded a nonland card, put a +1/+1 counter on that creature.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Merfolk").withCounter(CounterType.PLUS_ONE_PLUS_ONE), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.Connive(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "631"
        artist = "Grace Zhu"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecbba25e-40fd-43f5-90c8-786ce9c27075.jpg?1783903070"
    }
}
