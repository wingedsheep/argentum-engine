package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Noggle Ransacker
 * {2}{U/R}
 * Creature — Noggle Rogue
 * 2/1
 * When this creature enters, each player draws two cards, then discards a card at random.
 *
 * Same two-pass shape as Burning Inquiry: every player draws first (APNAP), and only then does
 * each player discard a card at random.
 */
val NoggleRansacker = card("Noggle Ransacker") {
    manaCost = "{2}{U/R}"
    typeLine = "Creature — Noggle Rogue"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, each player draws two cards, then discards a card at random."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(2)) then
            Effects.ForEachPlayer(Player.Each, Patterns.Hand.discardRandom(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Noggles live purely by what they can scavenge. There is not a single thing a noggle eats, wears, or uses that did not once belong to another."
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6dbe4e2-77f3-4764-b9fb-b555a1228bf3.jpg?1783942671"
        ruling("2008-08-01", "First the player whose turn it is draws two cards, then each other player in turn order does so. Then the player whose turn it is randomly selects a card from their hand, then each other player in turn order does so. Finally, all cards selected this way are discarded at the same time.")
    }
}
