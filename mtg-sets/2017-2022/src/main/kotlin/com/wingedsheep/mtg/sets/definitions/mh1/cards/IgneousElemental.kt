package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val IgneousElemental = card("Igneous Elemental") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 3
    oracleText = "This spell costs {2} less to cast if there is a land card in your graveyard.\n" +
        "When this creature enters, you may have it deal 2 damage to target creature."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(2),
            gating = CostGating.OnlyIf(Conditions.CompareAmounts(
                DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land), ComparisonOperator.GTE, 1
            ))
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.DealDamage(2, t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Anastasia Ovchinnikova"
        flavorText = "Volcanic violence made manifest."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/974bf524-5322-4287-ac49-face12655874.jpg?1783933110"
        ruling("2019-06-14", "Igneous Elemental costs only {2} less to cast if you have more than one land card in your graveyard.")
    }
}
