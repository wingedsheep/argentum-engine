package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter

val PhantomTiger = card("Phantom Tiger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat Spirit"
    power = 1
    toughness = 0
    oracleText = "This creature enters with two +1/+1 counters on it.\n" +
        "If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature."

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 2, selfOnly = true))
    replacementEffect(PreventDamageByRemovingCounter())

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32839296-e583-4f71-aa44-dbe16408665e.jpg"
        ruling("2022-12-08", "Simultaneous damage from several sources removes only one counter.")
        ruling("2022-12-08", "The prevention still works with no counters left.")
        ruling("2022-12-08", "Unpreventable damage still removes a counter.")
    }
}
