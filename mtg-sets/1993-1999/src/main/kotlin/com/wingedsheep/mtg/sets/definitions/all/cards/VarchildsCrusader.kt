package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VarchildsCrusader = card("Varchild's Crusader") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 2
    oracleText = "{0}: This creature can't be blocked this turn except by Walls. Sacrifice this creature at the " +
        "beginning of the next end step."

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.GrantCantBeBlockedExceptBy(
            EffectTarget.Self,
            GameObjectFilter.Creature.withSubtype(Subtype.WALL)
        ) then Effects.CreateDelayedTrigger(step = Step.END, effect = SacrificeSelfEffect)
        description = "{0}: This creature can't be blocked this turn except by Walls. Sacrifice this creature at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82a"
        artist = "Mark Poole"
        flavorText = "\"We could have peace, but Varchild would rather have the maps of the new Kjeldor drawn in Balduvian blood.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5ade7ad-ce32-4296-8cec-20bd79c7b16a.jpg?1783947175"
    }
}
