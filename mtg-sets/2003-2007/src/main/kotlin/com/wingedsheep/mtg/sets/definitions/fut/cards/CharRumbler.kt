package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Char-Rumbler
 * {2}{R}{R}
 * Creature — Elemental
 * -1/3
 * Double strike
 * {R}: This creature gets +1/+0 until end of turn.
 *
 * Printed with a *negative* base power (CR 107.1b). While its power is 0 or less it assigns no
 * combat damage; double strike still creates the first-strike combat damage step, and each step
 * reads its power afresh, so pumping between the two steps changes the second hit.
 */
val CharRumbler = card("Char-Rumbler") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = -1
    toughness = 3
    oracleText = "Double strike\n{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.DOUBLE_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        description = "{R}: This creature gets +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Kev Walker"
        flavorText = "Elementals flourished as Dominaria healed and new forms of life adapted to the land's reinfusion with mana."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae256118-3a7c-4b6e-b716-ba1ddfb4fb85.jpg?1783943107"
        ruling("2007-05-01", "Yes, Char-Rumbler's printed power is -1. While its power is -1 or 0, it simply deals no combat damage.")
        ruling("2007-05-01", "A first strike damage step will be created if Char-Rumbler is in combat, even if its power is 0 or less. The normal combat damage step will follow.")
        ruling("2007-05-01", "If Char-Rumbler's power changes between the assignment of first-strike combat damage and the assignment of normal combat damage, Char-Rumbler will deal a different amount of damage in each combat damage step.")
    }
}
