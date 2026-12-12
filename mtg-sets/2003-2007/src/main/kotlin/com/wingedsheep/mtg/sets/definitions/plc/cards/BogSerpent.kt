package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Bog Serpent — Planar Chaos #84
 * {5}{B} · Creature — Serpent · 5/5
 *
 * This creature can't attack unless defending player controls a Swamp.
 * When you control no Swamps, sacrifice this creature.
 *
 * The colorshifted Sea Serpent. The second ability is a state trigger: it triggers whenever you
 * control no Swamps, not only as the last one leaves.
 */
val BogSerpent = card("Bog Serpent") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Serpent"
    power = 5
    toughness = 5
    oracleText = "This creature can't attack unless defending player controls a Swamp.\n" +
        "When you control no Swamps, sacrifice this creature."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Swamp"))
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(
            GameObjectFilter.Land.withSubtype(Subtype.SWAMP),
            negate = true,
        )
        effect = SacrificeSelfEffect
        description = "When you control no Swamps, sacrifice this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Thomas M. Baxa"
        flavorText = "\"We thought it was a fallen tree trunk. Then it ate Snod.\"\n—Sneed, goblin barkwright"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2958de76-a5ec-4e14-a025-4fe0e84c8b4b.jpg?1783943151"
    }
}
