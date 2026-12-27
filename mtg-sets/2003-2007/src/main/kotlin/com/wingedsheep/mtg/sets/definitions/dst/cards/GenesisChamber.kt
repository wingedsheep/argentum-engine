package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GenesisChamber = card("Genesis Chamber") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a nontoken creature enters, if this artifact is untapped, that creature's controller " +
        "creates a 1/1 colorless Myr artifact creature token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken()).enters()
        interveningIf = Conditions.SourceIsUntapped
        effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Myr"), artifactToken = true,
            controller = EffectTarget.ControllerOfTriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Mark Tedin"
        flavorText = "\"As the experimental population grows, so do the number of myr. It's a perfect equilibrium.\"\n—Memnarch"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0a66ded-c697-4bab-8abf-464185f32a70.jpg?1783944424"
    }
}
