package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Turn the Tide
 * {1}{U}
 * Instant
 * Creatures your opponents control get -2/-0 until end of turn.
 */
val TurnTheTide = card("Turn the Tide") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Creatures your opponents control get -2/-0 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesOpponentsControl,
            Effects.ModifyStats(power = -2, toughness = 0, target = EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Jason Felix"
        flavorText = "\"Let their mindless armies come and face the might of genius.\"\n—Varil, Neurok partisan"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdc91fc7-7927-4c5d-888a-f40cbf658866.jpg?1783941386"
    }
}
