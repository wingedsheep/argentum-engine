package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val KitsuneBonesetter = card("Kitsune Bonesetter") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Cleric"
    power = 0
    toughness = 1
    oracleText = "{T}: Prevent the next 3 damage that would be dealt to target creature this turn. Activate only if you have more cards in hand than each opponent."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(3, t)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.CompareAmounts(
                    DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
                    DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
                )
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Heather Hudson"
        flavorText = "\"He kept generations whole before the Kami War, and now he turns his century of wisdom to healing the latest casualties.\"\n—Eight-and-a-Half-Tails"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a94c12e0-8eb1-43f9-a421-43ca9bcffb0e.jpg?1783944170"
    }
}
