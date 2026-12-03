package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Morbid Plunder — Mirrodin Besieged #47 (canonical / earliest real printing, 2011)
 * {1}{B}{B} · Sorcery
 *
 * Return up to two target creature cards from your graveyard to your hand.
 */
val MorbidPlunder = card("Morbid Plunder") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return up to two target creature cards from your graveyard to your hand."

    spell {
        target = TargetObject(
            count = 2,
            optional = true,
            filter = TargetFilter.CreatureInYourGraveyard
        )
        effect = Effects.ForEachTarget(
            Effects.Move(EffectTarget.ContextTarget(0), Zone.HAND)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Mike Bierek"
        flavorText = "Even the dead are raw materials for the Phyrexian vision of perfection."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd6a8817-05fc-400e-9464-b7d925c5c312.jpg?1783941384"
    }
}
