package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnergyArc = card("Energy Arc") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Untap any number of target creatures. Prevent all combat damage that would be dealt to and dealt " +
        "by those creatures this turn."

    spell {
        targets(TargetFilter.Creature, unlimited = true)
        effect = Effects.ForEachTarget(
            Effects.Untap(EffectTarget.ContextTarget(0)),
            Effects.PreventCombatDamageToAndBy(EffectTarget.ContextTarget(0)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Terese Nielsen"
        flavorText = "\"Relent, and you may transcend your situation.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f81cd99e-902a-44dd-8928-803a96fe25c4.jpg?1783947168"
        ruling("2007-09-16", "Energy Arc can target untapped creatures. The second part of the effect will still affect them.")
        ruling("2007-09-16", "The number of target creatures may be zero.")
    }
}
