package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OgreSavant = card("Ogre Savant") {
    manaCost = "{4}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Ogre Wizard"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, if {U} was spent to cast it, return target creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredBlue = 1)
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Paolo Parente"
        flavorText = "He's an oxymoron."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7448ed3-8720-4098-a3dd-9151ba10bb49.jpg"
        ruling("2006-02-01", "The ability is not optional.")
        ruling("2006-02-01", "If {U} was spent to cast Ogre Savant and no other creatures are on the battlefield, the Ogre will have to return itself.")
    }
}
