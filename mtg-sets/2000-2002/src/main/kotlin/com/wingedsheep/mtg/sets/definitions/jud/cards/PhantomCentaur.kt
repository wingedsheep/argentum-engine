package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter
import com.wingedsheep.sdk.scripting.ProtectionScope

val PhantomCentaur = card("Phantom Centaur") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Spirit"
    power = 2
    toughness = 0
    oracleText = "Protection from black\n" +
        "This creature enters with three +1/+1 counters on it.\n" +
        "If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this creature."

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 3, selfOnly = true))
    replacementEffect(PreventDamageByRemovingCounter())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c421c2f1-2137-41bd-9a89-74d8a76fb5c5.jpg"
        ruling("2004-10-04", "Applying protection from black first can prevent the damage without losing a counter.")
        ruling("2022-12-08", "Simultaneous damage from several sources removes only one counter.")
        ruling("2022-12-08", "The prevention still works with no counters left.")
        ruling("2022-12-08", "Unpreventable damage still removes a counter.")
    }
}
