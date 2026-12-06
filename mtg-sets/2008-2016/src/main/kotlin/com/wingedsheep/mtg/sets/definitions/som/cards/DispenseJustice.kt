package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Dispense Justice
 * {2}{W}
 * Instant
 * Target player sacrifices an attacking creature of their choice.
 * Metalcraft — That player sacrifices two attacking creatures of their choice instead if you
 * control three or more artifacts.
 *
 * An edict (Celestial Flare shape): the targeted player chooses, so "attacking" filters their
 * choice rather than a target. Metalcraft is checked as the spell resolves (Galvanic Blast shape).
 */
val DispenseJustice = card("Dispense Justice") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target player sacrifices an attacking creature of their choice.\n" +
        "Metalcraft — That player sacrifices two attacking creatures of their choice instead if you control three or more artifacts."

    spell {
        val p = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
            then = Effects.Sacrifice(GameObjectFilter.Creature.attacking(), 2, p),
            otherwise = Effects.Sacrifice(GameObjectFilter.Creature.attacking(), 1, p)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Austin Hsu"
        flavorText = "The Accorders never strike first, but they always strike back."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b3330a1-98b6-4b09-9bca-6c7c89447ba2.jpg?1783941747"
    }
}
