package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SacredRites = card("Sacred Rites") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Discard any number of cards. Creatures you control get +0/+1 until end of turn for each card " +
        "discarded this way."

    spell {
        effect = Patterns.Hand.discardAnyNumber() then Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(
                DynamicAmounts.fixed(0),
                DynamicAmounts.distinctEntitiesIn("discarded"),
                EffectTarget.IterationEntity
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d7f1dd0-ee1b-484a-949d-dde4c3340a09.jpg?1783945273"
    }
}
