package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitaniasBoon = card("Titania's Boon") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on each creature you control."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "276"
        artist = "Val Mayerik"
        flavorText = "When the winds rock the trees, listen for voices in the creaking of the trunks. If you hear your name, you are one of the Goddess's chosen."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8d64591-8552-4e94-b932-7a23922513a1.jpg?1783946311"
    }
}
