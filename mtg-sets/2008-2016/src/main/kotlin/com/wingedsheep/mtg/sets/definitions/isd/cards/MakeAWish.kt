package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Make a Wish
 * {3}{G}
 * Sorcery
 * Return two cards at random from your graveyard to your hand.
 *
 * The spell is still on the stack while it resolves, so it can't pick itself.
 */
val MakeAWish = card("Make a Wish") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return two cards at random from your graveyard to your hand."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Any))
            val chosen = chooseRandom(2, from = cards)
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "192"
        artist = "Howard Lyon"
        flavorText = "In Gavony wishing is taken as a sign of weakness, yet the wells usually brim with silver."
        imageUri =
            "https://cards.scryfall.io/normal/front/d/0/d0a8508d-25a7-4fb2-8aa3-349275f80c42.jpg?1783940913"
        ruling("2011-09-22", "Make a Wish isn't put into its owner's graveyard until it is finished resolving, so it can't be returned by its own effect.")
        ruling("2011-09-22", "The cards aren't randomly chosen until Make a Wish resolves.")
        ruling("2011-09-22", "If you only have one card in your graveyard when Make a Wish resolves, that card will be returned to your hand.")
    }
}
