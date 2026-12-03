package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Choking Fumes
 * {2}{W}
 * Instant
 * Put a -1/-1 counter on each attacking creature.
 */
val ChokingFumes = card("Choking Fumes") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put a -1/-1 counter on each attacking creature."

    spell {
        effect = Effects.ForEachInGroup(
            filter = GroupFilter.AttackingCreatures,
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Scott Chou"
        flavorText = "\"Fall to your knees and welcome our embrace.\"\n—Qal-Sha, Priest of Norn"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b9af543-5273-4754-ab7d-75d0b632240f.jpg"
    }
}
