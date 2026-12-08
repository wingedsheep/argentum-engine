package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Where Ancients Tread
 * {4}{R}
 * Enchantment
 * Whenever a creature you control with power 5 or greater enters, you may have this enchantment
 * deal 5 damage to any target.
 */
val WhereAncientsTread = card("Where Ancients Tread") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control with power 5 or greater enters, you may have this " +
        "enchantment deal 5 damage to any target."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.powerAtLeast(5).youControl()).enters()
        val anyTarget = target(Targets.Any)
        optional = true
        effect = Effects.DealDamage(5, anyTarget)
        description = "Whenever a creature you control with power 5 or greater enters, you may have " +
            "this enchantment deal 5 damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Never subtle nor cryptic is the reckoning of the mighty.\"\n—Mayael the Anima"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/797e3faa-9573-4639-be99-517708c06218.jpg?1783942556"
    }
}
