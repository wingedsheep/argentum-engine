package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Neurok Commando
 * {1}{U}{U}
 * Creature — Human Rogue
 * 2/1
 * Shroud
 * Whenever this creature deals combat damage to a player, you may draw a card.
 */
val NeurokCommando = card("Neurok Commando") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 1
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Whenever this creature deals combat damage to a player, you may draw a card."

    keywords(Keyword.SHROUD)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1))
        description = "Whenever this creature deals combat damage to a player, you may draw a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Matt Stewart"
        flavorText = "\"There's no more time for secluded study. Answers are there only for those with the courage to take them.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa7084f3-9335-401f-9a62-6f131351338d.jpg"
    }
}
