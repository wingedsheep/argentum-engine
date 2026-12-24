package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val NymrisOonasTrickster = card("Nymris, Oona's Trickster") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Faerie Knight"
    power = 1
    toughness = 6
    oracleText = "Flash\n" +
        "Flying\n" +
        "Whenever you cast your first spell during each opponent's turn, look at the top two cards of your " +
        "library. Put one of those cards into your hand and the other into your graveyard."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.castsNth(1)
        triggerRestriction = Conditions.IsOpponentsTurn
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(2))
            val (chosen, rest) = chooseExactlySplit(1, from = cards, prompt = "Choose a card to put into your hand")
            toHand(chosen)
            toGraveyard(rest)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Johannes Voss"
        flavorText = "Mischief is its own reward."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8cfc97a-3c8a-4d44-846b-7a523dc11878.jpg?1783928768"
    }
}
