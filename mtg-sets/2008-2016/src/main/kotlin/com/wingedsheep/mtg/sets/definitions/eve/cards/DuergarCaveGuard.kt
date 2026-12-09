package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Duergar Cave-Guard
 * {3}{R}
 * Creature — Dwarf Warrior
 * 1/3
 * Wither
 * {R/W}: This creature gets +1/+0 until end of turn.
 */
val DuergarCaveGuard = card("Duergar Cave-Guard") {
    manaCost = "{3}{R}"
    colorIdentity = "RW"
    typeLine = "Creature — Dwarf Warrior"
    power = 1
    toughness = 3
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "{R/W}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.WITHER)

    activatedAbility {
        cost = Costs.Mana("{R/W}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Dave Allsop"
        flavorText = "Duergars who grow too large to live in the tunnels are sent topside to defend " +
            "the entrances from intruders."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f48fda3d-5e6f-4f32-8fca-030521f6df98.jpg"
    }
}
