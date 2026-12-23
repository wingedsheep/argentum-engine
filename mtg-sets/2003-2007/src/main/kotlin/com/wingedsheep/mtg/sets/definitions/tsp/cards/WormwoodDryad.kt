package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wormwood Dryad
 * {2}{G}
 * Creature — Dryad
 * 3/1
 * {G}: This creature gains forestwalk until end of turn and deals 1 damage to you.
 * {B}: This creature gains swampwalk until end of turn and deals 1 damage to you.
 */
val WormwoodDryad = card("Wormwood Dryad") {
    manaCost = "{2}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Dryad"
    power = 3
    toughness = 1
    oracleText = "{G}: This creature gains forestwalk until end of turn and deals 1 damage to you. " +
        "(It can't be blocked as long as defending player controls a Forest.)\n" +
        "{B}: This creature gains swampwalk until end of turn and deals 1 damage to you. " +
        "(It can't be blocked as long as defending player controls a Swamp.)"

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.GrantKeyword(Keyword.FORESTWALK, EffectTarget.Self) then
            Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.Self)
        description = "{G}: This creature gains forestwalk until end of turn and deals 1 damage to you."
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.GrantKeyword(Keyword.SWAMPWALK, EffectTarget.Self) then
            Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.Self)
        description = "{B}: This creature gains swampwalk until end of turn and deals 1 damage to you."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "233"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d35ad370-1b7e-4926-9580-7acf919787f2.jpg?1783943204"
    }
}
