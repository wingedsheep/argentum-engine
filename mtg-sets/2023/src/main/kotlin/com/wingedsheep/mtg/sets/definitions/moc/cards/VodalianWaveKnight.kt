package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VodalianWaveKnight = card("Vodalian Wave-Knight") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Merfolk Knight"
    power = 3
    toughness = 3
    oracleText = "Whenever you draw a card, put a +1/+1 counter on each other Merfolk and/or Knight you control."

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl() and (GameObjectFilter.Any.withSubtype("Merfolk") or GameObjectFilter.Any.withSubtype("Knight")), excludeSelf = true), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Olivier Bernard"
        flavorText = "As Phyrexian portals roared open, she whispered a prayer to Svyelun for the strength to cleanse the sky."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9889fe0b-d93f-4f84-9081-4bc4efc4127a.jpg?1783917274"
        ruling("2023-04-14", "If a creature you control is both a Merfolk and a Knight, it gets one +1/+1 counter.")
    }
}
