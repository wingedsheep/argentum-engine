package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val PipersMelody = card("Piper's Melody") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Shuffle any number of target creature cards from your graveyard into your library."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, unlimited = true, optional = true)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            move(chosen, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "261"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "Those who follow nature's path eventually walk in a circle."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/642ea1f9-49f0-4e0d-8122-c3a305c149e9.jpg?1783945214"
    }
}
