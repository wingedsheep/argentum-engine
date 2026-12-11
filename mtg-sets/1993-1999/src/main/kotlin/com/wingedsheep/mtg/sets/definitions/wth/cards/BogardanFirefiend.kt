package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Bogardan Firefiend — Weatherlight #91
 * {2}{R} · Creature — Elemental Spirit · 2/1
 *
 * When this creature dies, it deals 2 damage to target creature.
 */
val BogardanFirefiend = card("Bogardan Firefiend") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Spirit"
    power = 2
    toughness = 1
    oracleText = "When this creature dies, it deals 2 damage to target creature."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Terese Nielsen"
        flavorText = "\"The next one who tells me to relax and curl up by a fire is dead.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80ff9650-d25f-4c6b-b96e-794b50af3f14.jpg?1783946729"
    }
}
