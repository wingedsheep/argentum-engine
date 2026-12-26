package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Ferocity = card("Ferocity") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature blocks or becomes blocked, you may put a +1/+1 counter on it."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val enchanted = Triggers.a(GameObjectFilter.Creature.attachedToBySource())

    val grow = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity))

    triggeredAbility {
        trigger = enchanted.blocks()
        effect = grow
    }

    triggeredAbility {
        trigger = enchanted.becomesBlocked()
        effect = grow
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "245"
        artist = "Pete Venters"
        flavorText = "\"You lot go on ahead. I'll keep killing them until it sticks.\"\n—Tahngarth"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4afda489-8397-4ad4-89dc-e8bad92db133.jpg?1783945925"
    }
}
