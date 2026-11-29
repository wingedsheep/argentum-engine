package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hideous Visage
 * {2}{B}
 * Sorcery
 *
 * Creatures you control gain intimidate until end of turn. (Each of those creatures can't be blocked
 * except by artifact creatures and/or creatures that share a color with it.)
 */
val HideousVisage = card("Hideous Visage") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Creatures you control gain intimidate until end of turn. (Each of those creatures can't be " +
        "blocked except by artifact creatures and/or creatures that share a color with it.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.GrantKeyword(Keyword.INTIMIDATE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Nils Hamm"
        flavorText = "\"Seeing you cower before me is its own reward.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25925751-b6cb-45a3-915f-d5ec3edcda78.jpg"
    }
}
