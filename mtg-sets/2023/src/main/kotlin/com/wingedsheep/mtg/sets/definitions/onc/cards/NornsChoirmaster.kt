package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NornsChoirmaster = card("Norn's Choirmaster") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Angel"
    power = 5
    toughness = 4
    oracleText = "Flying, first strike\n" +
        "Whenever a commander you control enters or attacks, proliferate. (Choose any number of permanents " +
        "and/or players, then give each another counter of each kind already there.)"

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    val commander = GameObjectFilter.Permanent.commander().youControl()
    triggeredAbility {
        trigger = Triggers.or(Triggers.a(commander).enters(), Triggers.a(commander).attacks())
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1da10c9f-4c9f-4eee-8480-665c453215d4.jpg?1783918163"
        ruling("2023-02-04", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2023-02-04", "If a permanent ever has both +1/+1 counters and -1/-1 counters on it at the same time, they're removed in pairs as a state-based action so that the permanent has only one of those kinds of counters on it.")
        ruling("2023-02-04", "You don't have to choose every permanent or player that has a counter, only the ones you want to add another counter to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2023-02-04", "To proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2023-02-04", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2023-02-04", "An ability that triggers \"Whenever you proliferate\" triggers even if you chose no permanents or players while doing so.")
    }
}
