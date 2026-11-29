package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Guardians' Pledge
 * {1}{W}{W}
 * Instant
 *
 * White creatures you control get +2/+2 until end of turn.
 */
val GuardiansPledge = card("Guardians' Pledge") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "White creatures you control get +2/+2 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE).youControl()),
            Effects.ModifyStats(2, 2, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Christopher Moeller"
        flavorText = "A dozen fighting for each other are worth a thousand fighting for themselves."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7e6105c-8633-46f7-a7ca-2a5c36c6d548.jpg"
    }
}
