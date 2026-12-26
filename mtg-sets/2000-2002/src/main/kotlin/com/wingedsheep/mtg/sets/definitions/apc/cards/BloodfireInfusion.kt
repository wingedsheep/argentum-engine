package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BloodfireInfusion = card("Bloodfire Infusion") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "{R}, Sacrifice enchanted creature: This Aura deals damage equal to the sacrificed creature's " +
        "power to each creature."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Sacrifice(GameObjectFilter.Creature.attachedToBySource()))
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(DynamicAmounts.sacrificedPower(), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2639e9b7-ed8c-48fd-a8b7-b99d8dad4bc0.jpg?1783945345"
        ruling("2004-10-04", "If this card is ever on a creature you don't control, it is put into the graveyard as a State-Based Action.")
    }
}
