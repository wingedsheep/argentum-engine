package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LadySpiderMaybelleReilly = card("Lady Spider, Maybelle Reilly") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 1
    toughness = 3
    oracleText = "Reach\n" +
        "Whenever you discard a card, put a +1/+1 counter on target Spider you control."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.discards()
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype("Spider")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "695"
        artist = "Bachzim"
        flavorText = "\"I built the suit with car parts. Finally getting to put my three university degrees to good use.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fef29f4-0216-4492-97f1-267c1c162ee2.jpg?1783903050"
    }
}
