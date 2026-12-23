package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoulBurn = card("Soul Burn") {
    manaCost = "{X}{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Spend only black and/or red mana on X.\n" +
        "Soul Burn deals X damage to any target. You gain life equal to the damage dealt, but not more " +
        "than the amount of {B} spent on X, the player's life total before the damage was dealt, the " +
        "planeswalker's loyalty before the damage was dealt, or the creature's toughness."

    spell {
        val victim = target(Targets.Any)
        xManaRestriction = setOf(Color.BLACK, Color.RED)
        effect = Effects.Pipeline {
            val black = DynamicAmounts.manaSpentOnX(Color.BLACK)
            val limit = storeNumber(
                DynamicAmounts.nonNegative(
                    DynamicAmounts.conditional(
                        Conditions.TargetIsPlayer(0),
                        DynamicAmounts.lifeTotal(victim.asPlayer),
                        DynamicAmounts.conditional(
                            Conditions.TargetMatchesFilter(GameObjectFilter.Planeswalker, 0),
                            DynamicAmounts.countersOn(victim, CounterType.LOYALTY),
                            DynamicAmounts.conditional(
                                Conditions.TargetMatchesFilter(GameObjectFilter.Creature, 0),
                                DynamicAmounts.toughnessOf(victim),
                                DynamicAmounts.xValue()
                            )
                        )
                    )
                )
            )
            val dealt = runStoringNumber {
                Effects.DealDamage(DynamicAmounts.xValue(), victim, damageDealtVariable = it)
            }
            run(Effects.GainLife(DynamicAmounts.min(black, DynamicAmounts.min(limit.amount, dealt.amount))))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb8e00d2-2381-4d45-bed8-c9bf738a9419.jpg?1783947495"
        ruling("2004-10-04", "Will give 1 life for each black mana used, but not more life than the amount of unprevented damage that is dealt.")
    }
}
