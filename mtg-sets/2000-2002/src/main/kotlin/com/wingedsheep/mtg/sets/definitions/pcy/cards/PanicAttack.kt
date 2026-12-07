package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Panic Attack
 * {2}{R}
 * Sorcery
 * Up to three target creatures can't block this turn.
 */
val PanicAttack = card("Panic Attack") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Up to three target creatures can't block this turn."

    spell {
        targets(TargetFilter.Creature, count = 3, optional = true)
        effect = Effects.ForEachTarget(Effects.CantBlock(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "98"
        artist = "Mike Ploog"
        flavorText = "Sometimes everyone decides to go for help at the same time."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89ec751c-08b5-4afb-bc08-8b2735b24f59.jpg"
    }
}
