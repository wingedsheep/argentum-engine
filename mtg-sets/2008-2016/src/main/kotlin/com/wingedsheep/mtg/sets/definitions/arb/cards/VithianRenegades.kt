package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vithian Renegades
 * {1}{R}{G}
 * Creature — Human Shaman
 * 3/2
 * When this creature enters, destroy target artifact.
 */
val VithianRenegades = card("Vithian Renegades") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature \u2014 Human Shaman"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, destroy target artifact."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Destroy(artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "rk post"
        flavorText = "\"Here is the proof that what has been done may yet be undone. The hope we thought dead will be gloriously reborn.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7459a075-1a5d-4053-ab49-21bb696b6400.jpg"
    }
}
