package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BeastmastersMagemark = card("Beastmaster's Magemark") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Creatures you control that are enchanted get +1/+1.\n" +
        "Whenever a creature you control that's enchanted becomes blocked, it gets +1/+1 until end of turn for each creature blocking it."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    val enchanted = GameObjectFilter.Creature.youControl().enchanted()

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(enchanted))
    }

    triggeredAbility {
        trigger = Triggers.a(enchanted).becomesBlocked()
        val blockers = DynamicAmounts.numberOfBlockers()
        effect = Effects.ModifyStats(blockers, blockers, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b5eea61-373a-4bca-a793-d6be7f6214e2.jpg"
    }
}
