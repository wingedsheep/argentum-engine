package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DeathWatch = card("Death Watch") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, its controller loses life equal to its power and you gain life " +
        "equal to its toughness."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.LoseLife(DynamicAmounts.triggeringPower(), EffectTarget.ControllerOfTriggeringEntity) then
            Effects.GainLife(DynamicAmounts.triggeringToughness())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Brian Horton"
        flavorText = "\"Watch death wait / Wait, death, watch / Steal breath swiftly / but steal life slowly.\"\n—Suq'Ata dirge"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e939d8f-6989-4884-989b-9cba566c9963.jpg?1783946994"
    }
}
