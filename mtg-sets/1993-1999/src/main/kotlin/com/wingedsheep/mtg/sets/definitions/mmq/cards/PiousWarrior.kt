package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.DamageType

val PiousWarrior = card("Pious Warrior") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Warrior"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature is dealt combat damage, you gain that much life."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage(damageType = DamageType.Combat)
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Jeff Miracola"
        flavorText = "The Cho-Arrim make no distinction between healers and soldiers."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc20c1f0-9883-484c-88d8-1cab08d0b210.jpg?1783945977"
    }
}
