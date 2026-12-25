package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TooGreedilyTooDeep = card("Too Greedily, Too Deep") {
    manaCost = "{5}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Put target creature card from a graveyard onto the battlefield under your control. That creature " +
        "deals damage equal to its power to each other creature."

    spell {
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(t, underYourControl = true) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.otherThan(t))) {
                Effects.DealDamage(DynamicAmounts.powerOf(t), it, damageSource = t)
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Anton Solovianchyk"
        flavorText = "\"The Dwarves tell no tale; but even as mithril was the foundation of their wealth, so also it was their destruction.\"\n—Gandalf"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/328b93f0-5078-4334-9c95-60ecdd17a388.jpg?1783916013"
        ruling("2023-06-16", "If the card you return to the battlefield isn't a creature on the battlefield, it has no power and therefore deals no damage.")
    }
}
