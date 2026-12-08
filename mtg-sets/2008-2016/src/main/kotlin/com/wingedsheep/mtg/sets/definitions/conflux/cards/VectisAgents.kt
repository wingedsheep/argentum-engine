package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vectis Agents
 * {3}{U}{B}
 * Artifact Creature — Human Rogue
 * 4/3
 * {U}{B}: This creature gets -2/-0 until end of turn and can't be blocked this turn.
 */
val VectisAgents = card("Vectis Agents") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Human Rogue"
    power = 4
    toughness = 3
    oracleText = "{U}{B}: This creature gets -2/-0 until end of turn and can't be blocked this turn."

    activatedAbility {
        cost = Costs.Mana("{U}{B}")
        effect = Effects.ModifyStats(-2, 0, EffectTarget.Self) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
        description = "Gets -2/-0 and can't be blocked this turn"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Chippy"
        flavorText = "With their life energy suppressed under their etherium enhancements, thieves from " +
            "Esper found it surprisingly easy to explore the ruins of Grixis."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e5ac1be-43e4-4535-8633-730f306c0d00.jpg?1783942464"
    }
}
