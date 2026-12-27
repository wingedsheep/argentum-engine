package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DesperatePlea = card("Desperate Plea") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Lesson"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Choose one or both —\n" +
        "• Return target creature card from your graveyard to the battlefield if its power is less than or " +
        "equal to the sacrificed creature's power.\n" +
        "• Destroy target creature."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        modal(chooseCount = 2, minChooseCount = 1) {
            mode("Return target creature card from your graveyard if its power is low enough") {
                val card = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.If(
                    Conditions.CompareAmounts(
                        DynamicAmounts.powerOf(card), ComparisonOperator.LTE, DynamicAmounts.sacrificedPower()
                    ),
                    Effects.PutOntoBattlefieldFromGraveyard(card)
                )
            }
            mode("Destroy target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Destroy(creature)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Shiyu"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b42b4b0e-39f6-4f93-a358-9bcec8d13b65.jpg?1783904827"
        ruling("2025-10-02", "Because you select targets for Desperate Plea before paying its additional cost, the first mode cannot target and return the creature you sacrificed.")
    }
}
