package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Cunning = card("Cunning") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3.\n" +
        "When enchanted creature attacks or blocks, sacrifice this Aura at the beginning of the next " +
        "cleanup step."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.CreateDelayedTrigger(
            step = Step.CLEANUP,
            effect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Kev Walker"
        flavorText = "\". . . Dry-walkers die\nWe feed on sweet flesh . . . .\"\n—*Rootwater Saga*"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52f36bb8-5a97-4596-8ca3-707665770c76.jpg?1783946525"
    }
}
