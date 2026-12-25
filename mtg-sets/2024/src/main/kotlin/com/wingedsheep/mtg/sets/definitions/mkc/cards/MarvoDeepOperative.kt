package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MarvoDeepOperative = card("Marvo, Deep Operative") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Octopus Rogue"
    power = 1
    toughness = 8
    oracleText = "Whenever Marvo attacks, clash with defending player. (Each clashing player reveals the top card " +
        "of their library, then puts that card on their choice of the top or bottom. A player wins if " +
        "their card had a greater mana value.)\n" +
        "Whenever you win a clash, draw a card. Then you may cast a spell from your hand with mana value 8 " +
        "or less without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Mechanic.clashWith(Player.DefendingPlayer)
    }

    triggeredAbility {
        trigger = Triggers.you.clashes(andWins = true)
        effect = Effects.DrawCards(1) then Effects.Pipeline {
            val cards = gather(Zone.HAND, filter = GameObjectFilter.Nonland.manaValueAtMost(8))
            castOneForFree(cards)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fdb30c1-0551-48b7-8bcb-d7e0dbb6690a.jpg?1783913055"
    }
}
