package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Hissing Iguanar
 * {2}{R}
 * Creature — Lizard
 * 3/1
 * Whenever another creature dies, you may have this creature deal 1 damage to target player or
 * planeswalker.
 *
 * The target is chosen when the ability goes on the stack; the "you may" is asked at resolution.
 */
val HissingIguanar = card("Hissing Iguanar") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 3
    toughness = 1
    oracleText = "Whenever another creature dies, you may have this creature deal 1 damage to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        optional = true
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, t)
        description = "you may have this creature deal 1 damage to target player or planeswalker."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Brandon Kitkouski"
        flavorText = "Viashino thrashes keep iguanars as hunting companions, giving them wounded captives as playthings."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b8b8b90-cb6e-4910-bc40-d96b78b0d70c.jpg?1783942560"
        ruling("2018-12-07", "If Hissing Iguanar dies at the same time as another creature, Hissing Iguanar's ability triggers.")
    }
}
