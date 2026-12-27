package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoundryHelix = card("Foundry Helix") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a permanent.\n" +
        "Foundry Helix deals 4 damage to any target. If the sacrificed permanent was an artifact, you gain 4 life."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Permanent))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(4, t) then Effects.If(
            Conditions.EntityMatches(EffectTarget.SacrificedAsCost(), GameObjectFilter.Artifact),
            Effects.GainLife(4)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "196"
        artist = "Zezhou Chen"
        flavorText = "Steel never forgets the strike of the forge."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c54b7c6-f94c-4349-8725-319c54240409.jpg?1783926817"
    }
}
