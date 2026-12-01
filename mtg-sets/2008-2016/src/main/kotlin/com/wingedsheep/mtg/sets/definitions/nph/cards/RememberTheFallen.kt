package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Remember the Fallen
 * {2}{W}
 * Sorcery
 * Choose one or both —
 * • Return target creature card from your graveyard to your hand.
 * • Return target artifact card from your graveyard to your hand.
 */
val RememberTheFallen = card("Remember the Fallen") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Choose one or both —\n" +
        "• Return target creature card from your graveyard to your hand.\n" +
        "• Return target artifact card from your graveyard to your hand."

    spell {
        modal(chooseCount = 2, minChooseCount = 1) {
            mode("Return target creature card from your graveyard to your hand") {
                val creature = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.ReturnToHand(creature)
            }
            mode("Return target artifact card from your graveyard to your hand") {
                val artifact = target(TargetFilter(GameObjectFilter.Artifact.ownedByYou(), zone = Zone.GRAVEYARD))
                effect = Effects.ReturnToHand(artifact)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d9b8325-2a28-4312-b778-40087f8ea778.jpg?1783941323"
    }
}
