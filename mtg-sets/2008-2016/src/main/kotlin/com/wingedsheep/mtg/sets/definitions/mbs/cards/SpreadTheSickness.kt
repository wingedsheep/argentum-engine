package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spread the Sickness
 * {4}{B}
 * Sorcery
 * Destroy target creature, then proliferate.
 */
val SpreadTheSickness = card("Spread the Sickness") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature, then proliferate. (Choose any number of permanents and/or players, " +
        "then give each another counter of each kind already there.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Destroy(creature) then Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Jaime Jones"
        flavorText = "Life is ephemeral. Phyrexia is eternal."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de42a771-4f5c-4295-b070-8cb857a0279e.jpg?1783941382"
    }
}
