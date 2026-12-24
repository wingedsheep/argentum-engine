package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Contempt = card("Contempt") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature attacks, return it and this Aura to their owners' hands at end of combat."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            watchedTarget = EffectTarget.TriggeringEntity,
            effect = Effects.ReturnToHand(EffectTarget.Self) then
                Effects.ReturnToHand(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Val Mayerik"
        flavorText = "\"Predictable little man. In all these years you taught me so much yet learned so little.\"\n—Volrath, to Starke"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1fa8e60-c32f-4586-b133-224f0aec3355.jpg?1783946570"
    }
}
