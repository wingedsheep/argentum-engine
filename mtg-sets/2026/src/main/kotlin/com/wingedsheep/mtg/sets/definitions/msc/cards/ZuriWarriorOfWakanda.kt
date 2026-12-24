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

val ZuriWarriorOfWakanda = card("Zuri, Warrior of Wakanda") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "Whenever you cast an artifact spell with mana value 4 or greater, put a +1/+1 counter on each " +
        "creature you control."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact.manaValueAtLeast(4))
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Andreas Zafiratos"
        flavorText = "Zuri is a veteran of T'Chaka's army and a mentor to his son. He is one of the few entrusted to carry the spear of Bashenga, the founder of the Panther tribe."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8225b51-d5a4-4b46-9a10-b581362b6a11.jpg?1783903275"
    }
}
