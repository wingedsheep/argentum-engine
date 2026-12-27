package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PurplePentapus = card("Purple Pentapus") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Octopus Starfish"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, surveil 1. (Look at the top card of your library. You may put it into " +
        "your graveyard.)\n" +
        "{2}{B}, Tap an untapped creature you control: Return this card from your graveyard to the " +
        "battlefield tapped."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.TapPermanents(1, GameObjectFilter.Creature))
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, tapped = true)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "233"
        artist = "Devin Elle Kurtz"
        flavorText = "Useful for whipping up a fictional plague in a pinch."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3ec1b6e-2f63-4b84-a101-8764c3e6d0f2.jpg?1783904781"
    }
}
