package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stream Hopper
 * {U/R}
 * Creature — Goblin
 * 1/1
 * {U/R}: This creature gains flying until end of turn.
 */
val StreamHopper = card("Stream Hopper") {
    manaCost = "{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "{U/R}: This creature gains flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U/R}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Dave Allsop"
        flavorText = "Like many who dwell in Shadowmoor now, he was robbed of his better half by the Aurora."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55371d0e-29da-4517-ab16-075782a1326f.jpg"
    }
}
