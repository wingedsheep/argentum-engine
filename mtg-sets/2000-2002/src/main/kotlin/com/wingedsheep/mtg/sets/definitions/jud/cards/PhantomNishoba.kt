package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter

val PhantomNishoba = card("Phantom Nishoba") {
    manaCost = "{5}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Cat Beast Spirit"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "This creature enters with seven +1/+1 counters on it.\n" +
        "Whenever this creature deals damage, you gain that much life.\n" +
        "If damage would be dealt to this creature, prevent that damage. Remove a +1/+1 counter from this " +
        "creature."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 7, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    replacementEffect(PreventDamageByRemovingCounter())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56ebc372-aabd-4174-a943-c7bf59e5028d.jpg?1783945106"
        ruling("2022-12-08", "If this creature has no +1/+1 counters on it (but is still on the battlefield because something else is raising its toughness), damage that would be dealt to it is still prevented.")
        ruling("2022-12-08", "If damage that would be dealt to this creature can't be prevented, the damage is dealt and a +1/+1 counter is removed from this creature.")
        ruling("2022-12-08", "If this creature would be dealt damage from multiple sources at the same time (say, because it's blocked by multiple creatures), all of the damage is prevented and only one +1/+1 counter is removed.")
    }
}
