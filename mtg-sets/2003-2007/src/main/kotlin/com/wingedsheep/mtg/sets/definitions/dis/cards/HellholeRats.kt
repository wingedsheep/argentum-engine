package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HellholeRats = card("Hellhole Rats") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "When this creature enters, target player discards a card. This creature deals damage to that player " +
        "equal to that card's mana value."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Discard(1, player) then
            Effects.DealDamage(DynamicAmounts.manaValueOf(Patterns.Hand.discarded), player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Kev Walker"
        flavorText = "\"I must speak with Momir Vig about creating a water-spouting watchdog.\"\n" +
            "—Mathvan, Prahv scrollwarden"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e1eb937-21d4-44b1-85e7-b95995865f44.jpg?1783943401"
    }
}
