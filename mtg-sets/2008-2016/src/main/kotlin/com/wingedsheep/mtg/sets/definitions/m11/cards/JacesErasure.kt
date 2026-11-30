package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Jace's Erasure — Magic 2011 #59
 * {1}{U} · Enchantment
 *
 * Whenever you draw a card, you may have target player mill a card.
 *
 * `Triggers.you.draws()` fires once per card drawn (CR 121.2), so drawing two cards puts two
 * triggers on the stack. The target is chosen when the trigger goes on the stack; the "may" is a
 * resolution-time yes/no (`optional = true`).
 */
val JacesErasure = card("Jace's Erasure") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever you draw a card, you may have target player mill a card."

    triggeredAbility {
        trigger = Triggers.you.draws()
        optional = true
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Jason Chan"
        flavorText = "\"You should try to clear your mind of idle thoughts. And if you can't, I will.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3662d1cc-1279-409f-9f0a-9c15c3407103.jpg?1783941824"
    }
}
