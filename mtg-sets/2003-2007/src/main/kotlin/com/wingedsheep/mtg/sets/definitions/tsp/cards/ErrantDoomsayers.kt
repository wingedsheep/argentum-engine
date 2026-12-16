package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Errant Doomsayers
 * {1}{W}
 * Creature — Human Rebel
 * 1/1
 * {T}: Tap target creature with toughness 2 or less.
 */
val ErrantDoomsayers = card("Errant Doomsayers") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 1
    toughness = 1
    oracleText = "{T}: Tap target creature with toughness 2 or less."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter(GameObjectFilter.Creature.toughnessAtMost(2)))
        effect = Effects.Tap(creature)
        description = "{T}: Tap target creature with toughness 2 or less."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Liz Danforth"
        flavorText = "\"Heed my words, traveler. Plagues, war, desolation . . . all mere hints of what is yet to come from Dominaria's vault of horrors.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61a2daf3-4d66-43f8-beda-285d85eefb57.jpg"
    }
}
