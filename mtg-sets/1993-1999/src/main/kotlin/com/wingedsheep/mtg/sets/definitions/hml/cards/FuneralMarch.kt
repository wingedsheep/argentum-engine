package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FuneralMarch = card("Funeral March") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature leaves the battlefield, its controller sacrifices a creature of their " +
        "choice."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.leaves()
        effect = Effects.Sacrifice(GameObjectFilter.Creature, target = EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Melissa A. Benson"
        flavorText = "\"This party is such fun—but it's a shame to mourn just one.\"\n—Irini Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/054c5678-63d1-45d9-bd51-43100fd10afd.jpg?1783947291"
    }
}
