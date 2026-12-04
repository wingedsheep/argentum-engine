package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Arc Trail — Scars of Mirrodin #81
 * {1}{R} · Sorcery
 *
 * Arc Trail deals 2 damage to any target and 1 damage to any other target.
 *
 * The Cone of Flame shape: the second slot is [TargetOther] over [Targets.Any], so the two
 * targets must differ.
 */
val ArcTrail = card("Arc Trail") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Arc Trail deals 2 damage to any target and 1 damage to any other target."

    spell {
        val first = target(Targets.Any)
        val second = target(TargetOther(Targets.Any))
        effect = Effects.DealDamage(2, first) then Effects.DealDamage(1, second)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Marc Simonetti"
        flavorText = "\"Don't try to hit your enemies. Concentrate on the space between them, and fill the air with doom.\"\n—Spear-Tribe teaching"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/445e3a0a-29a7-4dc0-80fe-569b9e751db3.jpg?1783941727"
    }
}
