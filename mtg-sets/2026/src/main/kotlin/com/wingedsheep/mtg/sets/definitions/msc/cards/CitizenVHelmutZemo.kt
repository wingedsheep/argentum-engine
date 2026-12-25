package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CitizenVHelmutZemo = card("Citizen V, Helmut Zemo") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Noble Villain"
    power = 2
    toughness = 2
    oracleText = "Lifelink\n" +
        "Whenever you gain life, put a +1/+1 counter on each Villain you control."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Villain")), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "650"
        artist = "Toni Infante"
        flavorText = "\"I have always been the savior of the human race. I'm simply wearing a more acceptable mask.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c2bdc18-9648-44a2-97dd-b0e03789d186.jpg?1783903065"
    }
}
