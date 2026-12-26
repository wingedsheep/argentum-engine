package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaprazzanRaider = card("Saprazzan Raider") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 1
    toughness = 2
    oracleText = "When this creature becomes blocked, return it to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Jeff Miracola"
        flavorText = "Some quick dagger work and then back to the sea—that's the Saprazzan way."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62493f34-cea8-4d9f-8781-005947b69c9d.jpg?1783945960"
        ruling("2004-10-04", "It returns as soon as it is blocked. It does not remain on the battlefield long enough to deal damage.")
    }
}
