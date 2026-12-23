package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Soulshriek = card("Soulshriek") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature you control gets +X/+0 until end of turn, where X is the number of creature cards " +
        "in your graveyard. Sacrifice that creature at the beginning of the next end step."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(
            DynamicAmounts.creatureCardsInYourGraveyard(), DynamicAmounts.fixed(0), t
        ) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.SacrificeTarget(t)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "John Bolton"
        flavorText = "\"The flesh is a casket for the soul.\"\n—Shauku, Endbringer"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c3bf717-2b88-4704-a7e9-f62dbb3d3d3d.jpg?1783947086"
    }
}
