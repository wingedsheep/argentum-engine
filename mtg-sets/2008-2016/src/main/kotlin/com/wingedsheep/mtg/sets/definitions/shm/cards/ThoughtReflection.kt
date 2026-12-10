package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Thought Reflection — Shadowmoor #53
 * {4}{U}{U}{U} · Enchantment
 *
 * If you would draw a card, draw two cards instead.
 *
 * Canonical printing: Shadowmoor, the card's first printing.
 *
 * Vnwxt, Verbose Host's replacement without the max-speed gate: a per-card [ReplaceDrawWith] on
 * your draws rather than a `ModifyDrawAmount` on the announcement, since the text says "draw a
 * card" and never refers to the number of cards drawn. CR 614.5 keeps it from re-applying to its
 * own two draws, so Harmonize's three draws become six, and two Reflections quadruple (rulings).
 */
val ThoughtReflection = card("Thought Reflection") {
    manaCost = "{4}{U}{U}{U}"
    typeLine = "Enchantment"
    oracleText = "If you would draw a card, draw two cards instead."

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.DrawCards(2),
            appliesTo = EventPattern.DrawEvent(player = Player.You),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Terese Nielsen & Ron Spencer"
        flavorText = "Knowledge fills the mind of a fool and opens the mind of the sage."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3090b11-3df3-40bc-bd3c-27218c2e19e2.jpg?1783942758"
        ruling("2020-08-07", "If a spell or ability causes you to draw multiple cards, Thought Reflection's effect doubles each card draw. For example, if you cast Harmonize (\"Draw three cards\"), you'll draw six cards.")
        ruling("2020-08-07", "The effects of multiple Thought Reflections are cumulative. For example, if you have two Thought Reflections on the battlefield, you'll draw four times the original number of cards. If you have three, you'll draw eight times the number of cards, and so on.")
        ruling("2020-08-07", "If two or more replacement effects would apply to a card-drawing event, the player who's drawing the card chooses what order to apply them.")
    }
}
