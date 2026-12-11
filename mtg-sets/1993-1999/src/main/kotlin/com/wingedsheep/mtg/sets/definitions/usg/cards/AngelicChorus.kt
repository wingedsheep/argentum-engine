package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Angelic Chorus — Urza's Saga #3
 * {3}{W}{W} · Enchantment
 *
 * Whenever a creature you control enters, you gain life equal to its toughness.
 *
 * The life gain reads the entering creature's toughness on resolution through
 * [DynamicAmounts.triggeringToughness] (last-known information if it has already left), as on
 * Trostani, Selesnya's Voice.
 */
val AngelicChorus = card("Angelic Chorus") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control enters, you gain life equal to its toughness."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.GainLife(DynamicAmounts.triggeringToughness())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Ron Spencer"
        flavorText = "The very young and the very old know best the song the angels sing."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/907bf221-a1bf-41ab-9b7e-e5a64c385642.jpg?1783946378"
    }
}
