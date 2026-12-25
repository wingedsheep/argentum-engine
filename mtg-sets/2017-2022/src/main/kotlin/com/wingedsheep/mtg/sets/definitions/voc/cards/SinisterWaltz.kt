package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SinisterWaltz = card("Sinister Waltz") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Choose three target creature cards in your graveyard. Return two of them at random to the " +
        "battlefield and put the other on the bottom of your library."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, count = 3)
        effect = Effects.Pipeline {
            val (returned, rest) = chooseRandomSplit(2, gather(CardSource.ChosenTargets))
            move(returned, CardDestination.ToZone(Zone.BATTLEFIELD))
            move(rest, CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Jason Rainville"
        flavorText = "For one evening, the dueling bloodlines channeled their feuds into elaborate footwork."
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e44f81b2-768f-4874-99e3-2f87b73b0159.jpg?1783924997"
        ruling("2021-11-19", "If only one or two creatures cards are legal targets as Sinister Waltz resolves, all the legal targets will be put onto the battlefield and no cards will be put on the bottom of your library.")
    }
}
