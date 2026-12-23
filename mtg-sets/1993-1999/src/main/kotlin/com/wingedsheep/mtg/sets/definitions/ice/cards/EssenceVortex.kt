package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EssenceVortex = card("Essence Vortex") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Destroy target creature unless its controller pays life equal to its toughness. A creature " +
        "destroyed this way can't be regenerated."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.PayDynamicLife(DynamicAmounts.nonNegative(DynamicAmounts.toughnessOf(creature))),
            player = EffectTarget.TargetController,
            suffer = Effects.Destroy(creature, noRegenerate = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "287"
        artist = "Margaret Organ-Kean"
        flavorText = "Masters who sacrifice for servants will receive the gift of loyalty."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe07e496-5070-4116-a91a-a3bbe19c12af.jpg?1783947467"
    }
}
