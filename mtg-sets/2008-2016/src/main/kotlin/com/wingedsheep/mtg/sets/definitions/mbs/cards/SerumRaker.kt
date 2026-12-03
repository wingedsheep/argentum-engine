package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Serum Raker
 * {2}{U}{U}
 * Creature — Phyrexian Drake
 * 3/2
 * Flying
 * When this creature dies, each player discards a card.
 */
val SerumRaker = card("Serum Raker") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Drake"
    power = 3
    toughness = 2
    oracleText = "Flying\nWhen this creature dies, each player discards a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.EachPlayerDiscards(1)
        description = "When this creature dies, each player discards a card."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Austin Hsu"
        flavorText = "The serum from the blinkmoths they gather greases the joints of witch engines."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f157d08a-7cd7-4120-a8bb-1b50fa0ba99b.jpg?1783941387"
    }
}
