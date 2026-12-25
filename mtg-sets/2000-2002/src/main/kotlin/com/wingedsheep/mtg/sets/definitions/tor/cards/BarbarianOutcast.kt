package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Barbarian Outcast — Torment #92
 * {1}{R} · Creature — Human Barbarian Beast · 2/2
 *
 * When you control no Swamps, sacrifice this creature.
 *
 * The sacrifice is a state trigger (CR 603.8): it watches for the condition being true rather than
 * for a Swamp leaving, so it also triggers if this creature arrives while you control no Swamps.
 */
val BarbarianOutcast = card("Barbarian Outcast") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian Beast"
    power = 2
    toughness = 2
    oracleText = "When you control no Swamps, sacrifice this creature."

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Swamp"), negate = true)
        effect = SacrificeSelfEffect
        description = "When you control no Swamps, sacrifice this creature"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9d67b5c-ab20-456e-8ff5-7521be8273b2.jpg?1783945150"
    }
}
