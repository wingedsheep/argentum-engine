package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Stronghold Rats
 * {2}{B}
 * Creature — Rat
 * 2/1
 *
 * Shadow (This creature can block or be blocked by only creatures with shadow.)
 * Whenever this creature deals combat damage to a player, each player discards a card.
 */
val StrongholdRats = card("Stronghold Rats") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever this creature deals combat damage to a player, each player discards a card."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.EachPlayerDiscards(1)
        description = "Whenever this creature deals combat damage to a player, each player discards a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Brandon Kitkouski"
        flavorText = "In the stronghold's dungeons, the shadows hide in the vermin."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/6006922b-20f8-4f38-9522-9851541a6de5.jpg?1783943112"
    }
}
