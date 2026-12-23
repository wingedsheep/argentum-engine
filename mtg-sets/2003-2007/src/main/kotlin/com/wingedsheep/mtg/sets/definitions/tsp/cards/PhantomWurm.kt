package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter

/**
 * Phantom Wurm
 * {4}{G}{G}
 * Creature — Wurm Spirit
 * 2/0
 * This creature enters with four +1/+1 counters on it.
 * If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature.
 */
val PhantomWurm = card("Phantom Wurm") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm Spirit"
    power = 2
    toughness = 0
    oracleText = "This creature enters with four +1/+1 counters on it.\n" +
        "If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature."

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 4,
        selfOnly = true
    ))

    replacementEffect(PreventDamageByRemovingCounter())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "211"
        artist = "Alan Pollack"
        flavorText = "It died with the forest, yet both linger on in twisted form."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c94722ba-adb5-4613-b8f0-da1c34591c10.jpg?1783943208"
        ruling("2022-12-08", "If this creature would be dealt damage from multiple sources at the same time (say, because it's blocked by multiple creatures), all of the damage is prevented and only one +1/+1 counter is removed.")
        ruling("2022-12-08", "If damage that would be dealt to this creature can't be prevented, the damage is dealt and a +1/+1 counter is removed from this creature.")
        ruling("2022-12-08", "If this creature has no +1/+1 counters on it (but is still on the battlefield because something else is raising its toughness), damage that would be dealt to it is still prevented.")
    }
}
