package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Heart of Light
 * {2}{W}
 * Enchantment — Aura
 * Enchant creature
 * Prevent all damage that would be dealt to and dealt by enchanted creature.
 */
val HeartOfLight = card("Heart of Light") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature (Target a creature as you cast this. This card enters attached to that creature.)\n" +
        "Prevent all damage that would be dealt to and dealt by enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    // Prevent all damage dealt TO the enchanted creature
    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.EnchantedCreature)
        )
    )

    // Prevent all damage dealt BY the enchanted creature
    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.Any.attachedToBySource())
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Luca Zontini"
        flavorText = "\"There is a shining in the mortal heart that even the kami cannot reach.\"\n—Sensei Golden-Tail"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8566f5e-0ec5-4c9b-8b5b-4e580b20522a.jpg?1783944215"
    }
}
