package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Blinding Souleater
 * {3}
 * Artifact Creature — Phyrexian Cleric
 * 1/3
 * {W/P}, {T}: Tap target creature. ({W/P} can be paid with either {W} or 2 life.)
 */
val BlindingSouleater = card("Blinding Souleater") {
    manaCost = "{3}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Phyrexian Cleric"
    power = 1
    toughness = 3
    oracleText = "{W/P}, {T}: Tap target creature. ({W/P} can be paid with either {W} or 2 life.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W/P}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2220e9dd-f1d8-4a69-9df9-1322e4a5cdc7.jpg?1783941296"
    }
}
