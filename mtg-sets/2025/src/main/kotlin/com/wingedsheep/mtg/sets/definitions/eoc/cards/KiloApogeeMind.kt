package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KiloApogeeMind = card("Kilo, Apogee Mind") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Artifact Creature — Robot Artificer"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Whenever Kilo becomes tapped, proliferate. (Choose any number of permanents and/or players, then " +
        "give each another counter of each kind already there.)"

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Tuan Duong Chu"
        flavorText = "Both sculptor and sculpted."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/307a859e-eb80-4af6-b731-92e4767b5100.jpg?1783906067"
        ruling("2025-07-25", "If Kilo is tapped to station a permanent, its last ability will resolve before the station ability resolves.")
        ruling("2025-07-25", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can’t choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2025-07-25", "If a permanent or player has more than one kind of counter on them, and you choose for that permanent or player to get additional counters, that permanent or player must get one of each kind of counter they already have. You can’t have them get just one kind of counter they already have and not the others.")
        ruling("2025-07-25", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it’s too late for anyone to respond.")
        ruling("2025-07-25", "You don’t have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since “any number” includes zero, you don’t have to choose any permanents at all, and you don’t have to choose any players at all.")
    }
}
