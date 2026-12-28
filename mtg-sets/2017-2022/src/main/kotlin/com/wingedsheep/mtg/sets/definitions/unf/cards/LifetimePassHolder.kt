package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LifetimePassHolder = card("\"Lifetime\" Pass Holder") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Guest"
    power = 2
    toughness = 1
    oracleText = "This creature enters tapped.\n" +
        "When this creature dies, open an Attraction.\n" +
        "Whenever you roll to visit your Attractions, if you roll a 6, you may return this card from your graveyard to the battlefield."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.you.rollsToVisit(result = 6)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fede7f75-0dff-4f3e-816d-e52b43e8b33b.jpg?1783920578"
    }
}
