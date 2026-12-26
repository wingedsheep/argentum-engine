package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Soulcatcher = card("Soulcatcher") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever a creature with flying dies, put a +1/+1 counter on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Ron Spencer"
        flavorText = "\"Holy couriers guide aven spirits up to the home of the Ancestor.\"\n—Mystic elder"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14d24d2f-699b-46d8-9353-45e6a67f99d2.jpg?1783945274"
        ruling("2016-06-08", "If another creature with flying is dealt lethal damage at the same time as Soulcatcher, they’ll be destroyed at the same time. Soulcatcher’s ability won’t save it.")
    }
}
