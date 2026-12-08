package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gleam of Resistance
 * {4}{W}
 * Instant
 * Creatures you control get +1/+2 until end of turn. Untap those creatures.
 * Basic landcycling {1}{W}
 *
 * One pass over the group (War Flare's shape), so "those creatures" are exactly the ones pumped.
 */
val GleamOfResistance = card("Gleam of Resistance") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +1/+2 until end of turn. Untap those creatures.\n" +
        "Basic landcycling {1}{W} ({1}{W}, Discard this card: Search your library for a basic land " +
        "card, reveal it, put it into your hand, then shuffle.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(1, 2, EffectTarget.IterationEntity) then
                Effects.Untap(EffectTarget.IterationEntity)
        )
    }

    keywordAbility(KeywordAbility.basicLandcycling("{1}{W}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b9a8e0b-bee8-4b0d-b671-a5d8084d82ee.jpg?1783942493"
    }
}
