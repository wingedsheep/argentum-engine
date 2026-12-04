package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Vigil for the Lost — Scars of Mirrodin #26
 * {3}{W} · Enchantment
 *
 * Whenever a creature you control dies, you may pay {X}. If you do, you gain X life.
 *
 * X is chosen and paid as the trigger resolves ([Effects.MayPayX]); the life gained reads that X.
 */
val VigilForTheLost = card("Vigil for the Lost") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control dies, you may pay {X}. If you do, you gain X life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.MayPayX(
            then = Effects.GainLife(DynamicAmounts.xValue())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Igor Kieryluk"
        flavorText = "\"As she grew cold in my arms, I swore an oath that her funeral pyre would be dwarfed by a bonfire of our enemies.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a87b48b-2ae9-4753-8719-62411f94ca87.jpg?1783941741"
    }
}
