package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val SelectiveAdaptation = card("Selective Adaptation") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal the top seven cards of your library. Choose from among them a card with flying, a card " +
        "with first strike, and so on for double strike, deathtouch, haste, hexproof, indestructible, " +
        "lifelink, menace, reach, trample, and vigilance. Put one of the chosen cards onto the " +
        "battlefield, the other chosen cards into your hand, and the rest into your graveyard."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(7))
            reveal(revealed)
            val keywords = listOf(
                Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH,
                Keyword.HASTE, Keyword.HEXPROOF, Keyword.INDESTRUCTIBLE, Keyword.LIFELINK,
                Keyword.MENACE, Keyword.REACH, Keyword.TRAMPLE, Keyword.VIGILANCE,
            )
            val chosen = chooseOnePerCategory(
                revealed,
                categories = keywords.map { GameObjectFilter.Any.withKeyword(it) },
                distinctPicks = true,
            )
            val (permanent, hand) = chooseExactlySplit(1, chosen, prompt = "Choose a card to put onto the battlefield")
            move(permanent, CardDestination.ToZone(Zone.BATTLEFIELD))
            toHand(hand)
            toGraveyard(exclude(revealed, chosen))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adbd8ffa-c7d3-4ef6-b3a7-8a967b50ce49.jpg?1783931208"
        ruling("2020-04-17", "If a card has more than one of the listed keywords, you pick which keyword you’re choosing it for. For example, if you choose a card with flying and first strike, you may choose it as the card with flying and choose another card with first strike, or you may choose it as the card with first strike and choose another card with flying.")
    }
}
