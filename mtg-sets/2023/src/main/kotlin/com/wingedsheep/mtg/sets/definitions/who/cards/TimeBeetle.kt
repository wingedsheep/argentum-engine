package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val TimeBeetle = card("Time Beetle") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Alien Insect"
    power = 1
    toughness = 1
    oracleText = "Skulk (This creature can't be blocked by creatures with greater power.)\n" +
        "Parallel Universe — Whenever this creature deals combat damage to a player, time travel. (For " +
        "each suspended card you own and each permanent you control with a time counter on it, you may add " +
        "or remove a time counter.)"

    keywords(Keyword.SKULK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.TimeTravel()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c592af4-5470-4311-af05-761e5a9c46be.jpg?1783914665"
        ruling("2023-10-13", "Time counters are usually found on cards with suspend and vanishing, but may be found on other cards as well. Notably, Sagas use lore counters to track their progress, not time counters. You can't move a Saga's chapters forward and backward this way.")
        ruling("2023-10-13", "To time travel, look at each permanent you control with a time counter on it and each suspended card you own in exile with a time counter on it. For each of them, you choose whether you want to put a time counter on that card or permanent, remove a time counter from it, or do neither. Then those changes all happen simultaneously.")
    }
}
