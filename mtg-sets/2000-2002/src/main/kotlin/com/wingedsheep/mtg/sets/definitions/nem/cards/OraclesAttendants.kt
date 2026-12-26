package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OraclesAttendants = card("Oracle's Attendants") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 5
    oracleText = "{T}: All damage that would be dealt to target creature this turn by a source of your choice is " +
        "dealt to this creature instead."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = t,
            redirectTo = EffectTarget.Self,
            scope = RedirectScope.CONTINUOUS
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Dany Orizio"
        flavorText = "The future isn't sacred, but its speaker is."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2e0ea3e-9826-408d-835b-18dfecaac8af.jpg?1783945844"
    }
}
