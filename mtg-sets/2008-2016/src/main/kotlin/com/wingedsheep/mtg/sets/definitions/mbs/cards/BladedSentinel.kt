package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bladed Sentinel
 * {4}
 * Artifact Creature — Construct
 * 2/4
 * {W}: This creature gains vigilance until end of turn.
 */
val BladedSentinel = card("Bladed Sentinel") {
    manaCost = "{4}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 4
    oracleText = "{W}: This creature gains vigilance until end of turn."

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "98"
        artist = "Tomasz Jedruszek"
        flavorText = "The Mirran partisans created hundreds of patrol sentinels to divert Phyrexian assaults from the Tangle."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69959c54-1350-4c64-8e5a-fc8447bb979c.jpg"
    }
}
