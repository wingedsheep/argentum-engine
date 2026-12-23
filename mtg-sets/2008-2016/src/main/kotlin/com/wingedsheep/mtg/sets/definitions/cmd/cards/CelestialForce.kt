package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CelestialForce = card("Celestial Force") {
    manaCost = "{5}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 7
    oracleText = "At the beginning of each upkeep, you gain 3 life."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Véronique Meignaud"
        flavorText = "\"Wishing upon only one star seems like a failure of imagination.\"\n—Vish Kal, Blood Arbiter"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d51a3f0-2546-43c1-9a92-625997a24e9b.jpg?1783941255"
        ruling("2011-09-22", "In a Two-Headed Giant game, this ability triggers once at the beginning of each team’s upkeep.")
    }
}
