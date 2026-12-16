package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Spirit Loop
 * {1}{W}
 * Enchantment — Aura
 * Enchant creature you control
 * Whenever enchanted creature deals damage, you gain that much life.
 * When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 */
val SpiritLoop = card("Spirit Loop") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Whenever enchanted creature deals damage, you gain that much life.\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31ffb2e6-b1bc-41c5-9e52-294c060b1d45.jpg"
    }
}
