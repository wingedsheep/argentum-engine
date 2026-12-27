package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OverwhelmingVictory = card("Overwhelming Victory") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Lesson"
    oracleText = "Overwhelming Victory deals 5 damage to target creature. Each creature you control gains trample " +
        "and gets +X/+0 until end of turn, where X is the amount of excess damage dealt this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val excess = runStoringNumber {
                Effects.DealDamage(5, t, excessDamageVariable = it)
            }
            run(Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl()),
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity) then
                    Effects.ModifyStats(excess.amount, DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Joshua Raphael"
        flavorText = "\"Yes, we defeated you for all time. You will never rise from the ashes of your shame and humiliation!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/498b0bff-28f2-458f-844b-13814cfa8b14.jpg?1783904818"
        ruling("2025-10-02", "Excess damage has been dealt to a creature if the damage dealt to it is greater than lethal damage. Usually, this means damage greater than its toughness, although damage already marked on the creature is taken into account.")
    }
}
