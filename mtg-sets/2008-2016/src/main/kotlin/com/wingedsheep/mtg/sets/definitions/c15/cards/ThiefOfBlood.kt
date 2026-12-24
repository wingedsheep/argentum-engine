package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersRemovingCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ThiefOfBlood = card("Thief of Blood") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "As this creature enters, remove all counters from all permanents. This creature enters with a " +
        "+1/+1 counter on it for each counter removed this way."

    keywords(Keyword.FLYING)

    replacementEffect(EntersRemovingCounters(GameObjectFilter.Permanent, CounterType.PLUS_ONE_PLUS_ONE))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Cynthia Sheppard"
        flavorText = "Her hunger will not be denied."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6df10f38-6658-49ea-b996-45b33c02bd57.jpg?1783938112"
        ruling("2015-11-04", "If more than one Thief of Blood enters the battlefield at the same time, you can apply the replacement effect of any of them. That one will enter with additional +1/+1 counters due to its own ability and the others will not.")
        ruling("2015-11-04", "Experience counters aren't removed from players this way, but loyalty counters are removed from planeswalkers.")
    }
}
