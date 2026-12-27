package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtectionFromCardType
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Hexdrinker = card("Hexdrinker") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 2
    toughness = 1
    oracleText = "Level up {1} ({1}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 3-7\n" +
        "4/4\n" +
        "Protection from instants\n" +
        "LEVEL 8+\n" +
        "6/6\n" +
        "Protection from everything"

    levelUp("{1}")
    levelStriation(3, 7, power = 4, toughness = 4) {
        staticAbility(GrantProtectionFromCardType(CardType.INSTANT, GroupFilter.source()))
    }
    levelStriation(8, power = 6, toughness = 6) {
        staticAbility(GrantProtectionFromToGroup(ProtectionScope.Everything, GroupFilter.source()))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "168"
        artist = "Forrest Imel"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89f5cc05-5d9d-4709-b3c5-a6249c294acc.jpg?1797747314"
        ruling("2019-06-14", "If an effect has set Hexdrinker’s power and/or toughness to a specific value after it entered the battlefield, leveling up won’t change that characteristic.")
        ruling("2019-06-14", "Protection from instants means that Hexdrinker can’t be the target of instant spells or abilities from instant cards (such as an ability of an instant card that triggers when that card is cycled), and all damage that an instant spell or instant card would deal to it is prevented. Nothing other than these events is prevented or illegal.")
        ruling("2019-06-14", "Protection from everything means that Hexdrinker can’t be the target of any spells or abilities, it can’t be blocked, nothing can be attached to it, and all damage that would be dealt to it is prevented. It can still be affected in other ways (such as by Winds of Abandon cast for its overload cost, for example).")
        ruling("2019-06-14", "Level abilities count the number of level counters on the creature. Hexdrinker starts with zero level counters. Once it has at least three but no more than seven level counters, it’s 4/4 and has protection from instants. Once it has eight or more level counters, it’s 6/6 and has protection from everything. It always has level up {1}.")
    }
}
