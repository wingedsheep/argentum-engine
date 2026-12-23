package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SoulKiss = card("Soul Kiss") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{B}, Pay 1 life: Enchanted creature gets +2/+2 until end of turn. Activate no more than three " +
        "times each turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.PayLife(1))
        restrictions = listOf(ActivationRestriction.MaxPerTurn(3))
        effect = Effects.ModifyStats(2, 2, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "162"
        artist = "Nicola Leonard"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42fbf6a5-86fe-41a3-891e-f72f11ad0aee.jpg?1783947495"
    }
}
