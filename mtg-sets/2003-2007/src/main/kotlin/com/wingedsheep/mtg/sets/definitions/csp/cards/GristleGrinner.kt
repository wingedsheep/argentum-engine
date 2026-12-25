package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gristle Grinner
 * {4}{B}
 * Creature — Zombie
 * 3/3
 *
 * Whenever a creature dies, this creature gets +2/+2 until end of turn.
 */
val GristleGrinner = card("Gristle Grinner") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    oracleText = "Whenever a creature dies, this creature gets +2/+2 until end of turn."
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Dave Allsop"
        flavorText = "\"There it was, clawing the ice as it chittered and clicked its teeth. We fled in horror before it unearthed its grisly meal.\"\n—Aevar Borg, northern guide, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff8b607d-56c5-4a18-88b5-d5d0f50ef403.jpg"
    }
}
