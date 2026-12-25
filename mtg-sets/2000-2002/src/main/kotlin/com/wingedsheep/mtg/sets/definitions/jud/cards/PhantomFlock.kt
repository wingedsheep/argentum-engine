package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter

val PhantomFlock = card("Phantom Flock") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier Spirit"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "This creature enters with three +1/+1 counters on it.\n" +
        "If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 3, selfOnly = true))
    replacementEffect(PreventDamageByRemovingCounter())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/617d4246-c827-4742-ab6a-c5170c12cb87.jpg"
        ruling("2022-12-08", "Simultaneous damage from several sources removes only one counter.")
        ruling("2022-12-08", "The prevention still works with no counters left.")
        ruling("2022-12-08", "Unpreventable damage still removes a counter.")
    }
}
