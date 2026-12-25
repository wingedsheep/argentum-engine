package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AllOfHistoryAllAtOnce = card("All of History, All at Once") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Time travel. (For each suspended card you own and each permanent you control with a time counter " +
        "on it, you may add or remove a time counter.)\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    keywords(Keyword.STORM)

    spell {
        effect = Effects.TimeTravel()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb6c639c-0b8a-4369-b7d0-57aa1f83279a.jpg?1783914674"
        ruling("2023-10-13", "The copies are put directly onto the stack. They aren't cast and won't be counted by other spells with storm cast later in the turn.")
        ruling("2023-10-13", "A copy of a spell can be countered like any other spell, but each copy must be countered individually. Countering a spell with storm won't affect the copies.")
        ruling("2023-10-13", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2023-10-13", "Time counters are usually found on cards with suspend and vanishing, but may be found on other cards as well. Notably, Sagas use lore counters to track their progress, not time counters. You can't move a Saga's chapters forward and backward this way.")
        ruling("2023-10-13", "Spells cast from zones other than a player's hand and spells that were countered are counted by the storm ability.")
        ruling("2023-10-13", "To time travel, look at each permanent you control with a time counter on it and each suspended card you own in exile with a time counter on it. For each of them, you choose whether you want to put a time counter on that card or permanent, remove a time counter from it, or do neither. Then those changes all happen simultaneously.")
    }
}
