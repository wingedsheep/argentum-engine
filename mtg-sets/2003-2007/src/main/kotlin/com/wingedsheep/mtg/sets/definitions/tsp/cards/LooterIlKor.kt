package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Looter il-Kor — Time Spiral #66
 * {1}{U}
 * Creature — Kor Rogue
 * 1/1
 * Shadow
 * Whenever this creature deals damage to an opponent, draw a card, then discard a card.
 *
 * "Deals damage to an opponent" is any damage, combat or not (`Triggers.self.dealsDamage(Recipient.Opponent)`).
 * The draw and the discard happen in one resolution — no window in between.
 */
val LooterIlKor = card("Looter il-Kor") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kor Rogue"
    power = 1
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever this creature deals damage to an opponent, draw a card, then discard a card."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.DrawCards(1) then Patterns.Hand.discardCards(1)
        description = "Whenever this creature deals damage to an opponent, draw a card, then discard a card."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Mike Dringenberg"
        flavorText = "Unable to touch items of value, he goes forth to steal secrets instead."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/368ee06f-9021-4b65-9f53-9c326bf3a27f.jpg?1783943244"
        ruling(
            "2021-03-19",
            "You draw a card and discard a card all while Looter il-Kor's ability is resolving. Nothing can happen in between, and no player can take actions."
        )
    }
}
