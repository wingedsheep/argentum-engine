package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Slipstream Serpent
 * {7}{U}
 * Creature — Serpent
 * 6/6
 * This creature can't attack unless defending player controls an Island.
 * When you control no Islands, sacrifice this creature.
 * Morph {5}{U}
 */
val SlipstreamSerpent = card("Slipstream Serpent") {
    manaCost = "{7}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 6
    toughness = 6
    oracleText = "This creature can't attack unless defending player controls an Island.\n" +
        "When you control no Islands, sacrifice this creature.\n" +
        "Morph {5}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(
            GameObjectFilter.Land.withSubtype(Subtype.ISLAND),
            negate = true,
        )
        effect = SacrificeSelfEffect
    }

    morph = "{5}{U}"

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8dc6ee4-4b8a-4746-9d3f-4f66b3809670.jpg"
    }
}
