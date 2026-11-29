package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Corpse Lunge
 * {2}{B}
 * Instant
 * As an additional cost to cast this spell, exile a creature card from your graveyard.
 * Corpse Lunge deals damage equal to the exiled card's power to target creature.
 *
 * The exile additional cost records the card on the spell ([EffectTarget.ExiledAsCost]); at
 * resolution it is a card in exile, so its power reads its printed (or CDA) value.
 */
val CorpseLunge = card("Corpse Lunge") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, exile a creature card from your graveyard.\n" +
        "Corpse Lunge deals damage equal to the exiled card's power to target creature."

    additionalCost(
        Costs.additional.ExileCards(
            count = 1,
            filter = GameObjectFilter.Creature,
            fromZone = CostZone.GRAVEYARD
        )
    )

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.ExiledAsCost()), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Christopher Moeller"
        imageUri =
            "https://cards.scryfall.io/normal/front/2/a/2a74b987-527a-4560-a018-19d6bdf7e8b7.jpg?1783940960"
    }
}
