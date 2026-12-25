package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScareTactics = card("Scare Tactics") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Creatures you control get +1/+0 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "DiTerlizzi"
        flavorText = "\"Fear rules those weak enough to accept it.\"\n—Greven *il*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a9d4e11-ce2e-445a-9536-756a6687d6d7.jpg?1783946515"
    }
}
