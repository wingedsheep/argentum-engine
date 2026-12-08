package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Deathgreeter
 * {B}
 * Creature — Human Shaman
 * 1/1
 * Whenever another creature dies, you may gain 1 life.
 */
val Deathgreeter = card("Deathgreeter") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "Whenever another creature dies, you may gain 1 life."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Dominick Domingo"
        flavorText = "\"The bones of allies grant wisdom. The bones of enemies grant strength. " +
            "The bones of dragons grant life eternal.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de74fa19-943e-4606-a793-ab5ccbe8db4a.jpg?1783942567"
    }
}
