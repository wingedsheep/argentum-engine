package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Pride Guardian
 * {W}
 * Creature — Cat Monk
 * 0 / 3
 *
 * Defender
 * Whenever this creature blocks, you gain 3 life.
 */
val PrideGuardian = card("Pride Guardian") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Monk"
    oracleText = "Defender\nWhenever this creature blocks, you gain 3 life."
    power = 0
    toughness = 3

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Chris Rahn"
        flavorText = "\"Any hotheaded cub can raise a sword in anger.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8d8d723-743c-45d6-b11b-7213f4872cf1.jpg"
    }
}
