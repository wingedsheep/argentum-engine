package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ExpansionAlgorithm = card("Expansion Algorithm") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Proliferate X times. (To proliferate, choose any number of permanents and/or players, then give " +
        "each another counter of each kind already there.)"

    spell {
        effect = Effects.Repeat(DynamicAmounts.xValue(), Effects.Proliferate())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Serena Malyon"
        flavorText = "\"When you find an equation that works, all that's left is finding its many applications.\"\n—Zimone"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef261999-1c18-46f3-bbd6-72911e14328f.jpg?1783903861"
        ruling("2026-03-20", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2026-03-20", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2026-03-20", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2026-03-20", "If you proliferate multiple times, you don't have to choose the same set of players and/or permanents to get additional counters each time.")
        ruling("2026-03-20", "You don't have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2026-03-20", "While proliferating multiple times, players can't respond between proliferating the first time and proliferating the second time, and so on.")
    }
}
