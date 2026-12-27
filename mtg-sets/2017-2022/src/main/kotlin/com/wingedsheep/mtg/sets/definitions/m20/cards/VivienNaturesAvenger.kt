package com.wingedsheep.mtg.sets.definitions.m20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VivienNaturesAvenger = card("Vivien, Nature's Avenger") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Planeswalker — Vivien"
    startingLoyalty = 3
    oracleText = "+1: Put three +1/+1 counters on up to one target creature.\n" +
        "−1: Reveal cards from the top of your library until you reveal a creature card. Put that card into your hand and the rest on the bottom of your library in a random order.\n" +
        "−6: Target creature gets +10/+10 and gains trample until end of turn."

    loyaltyAbility(+1) {
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, t)
    }

    loyaltyAbility(-1) {
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Creature)
            reveal(seen)
            toHand(hit)
            toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
        }
    }

    loyaltyAbility(-6) {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(10, 10, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "298"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7ead409-3bce-47c8-ace7-498c38522369.jpg?1783932918"
        ruling("2019-07-12", "If there are no creature cards in your library as Vivien’s second ability resolves, you reveal your library then put it back in a random order.")
    }
}
