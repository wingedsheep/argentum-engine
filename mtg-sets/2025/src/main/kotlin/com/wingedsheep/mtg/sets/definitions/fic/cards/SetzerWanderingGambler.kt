package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val SetzerWanderingGambler = card("Setzer, Wandering Gambler") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Rogue Pilot"
    power = 2
    toughness = 2
    oracleText = "When Setzer enters, create The Blackjack, a legendary 3/3 colorless Vehicle artifact token with " +
        "flying and crew 2.\n" +
        "Whenever a Vehicle you control deals combat damage to a player, flip a coin.\n" +
        "Whenever you win a coin flip, create two tapped Treasure tokens."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreatePredefinedToken("The Blackjack")
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl().withSubtype("Vehicle")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.FlipCoin()
    }

    triggeredAbility {
        trigger = Triggers.you.flipsCoin(won = true)
        effect = Effects.CreateTreasure(2, tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Norikatsu Miyoshi"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e3e5b0f-c702-4671-ad95-ab0cda1ab83d.jpg?1783906343"
        ruling("2025-06-06", "Some effects that instruct a player to flip a coin care only about whether the coin comes up heads or tails. These effects don't normally cause any player to win or lose that coin flip.")
    }
}
