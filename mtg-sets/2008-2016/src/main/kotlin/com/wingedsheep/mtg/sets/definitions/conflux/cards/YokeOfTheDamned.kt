package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Yoke of the Damned
 * {1}{B}
 * Enchantment — Aura
 * Enchant creature
 * When a creature dies, destroy enchanted creature.
 */
val YokeOfTheDamned = card("Yoke of the Damned") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nWhen a creature dies, destroy enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.Destroy(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Paul Bonner"
        flavorText = "The demon's yoke is part leash, part noose."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4625e1-4ba4-43cd-8147-059e4d50fd37.jpg?1783942481"
    }
}
