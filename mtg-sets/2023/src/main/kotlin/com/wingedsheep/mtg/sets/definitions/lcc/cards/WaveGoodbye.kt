package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WaveGoodbye = card("Wave Goodbye") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return each creature without a +1/+1 counter on it to its owner's hand."

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.Creature.withoutCounter(CounterType.PLUS_ONE_PLUS_ONE)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Sam Hogg"
        flavorText = "Whatever the tide brings in, the shapers can wash away."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c6fb343-02f0-476f-ac3b-7880b11c447f.jpg?1783913921"
    }
}
