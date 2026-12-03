package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Praetor's Counsel
 * {5}{G}{G}{G}
 * Sorcery
 * Return all cards from your graveyard to your hand. Exile Praetor's Counsel. You have no maximum
 * hand size for the rest of the game.
 *
 * Praetor's Counsel is still on the stack while its graveyard is gathered, so it never returns
 * itself; `selfExile()` sends it to exile as it finishes resolving. The no-maximum-hand-size grant
 * lives on the player ([Effects.RemoveMaximumHandSize]), so it outlasts the exiled card.
 *
 * Canonical printing: Mirrodin Besieged (MBS). Later printings (C14, CMA) are in sets not
 * modelled here.
 */
val PraetorsCounsel = card("Praetor's Counsel") {
    manaCost = "{5}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return all cards from your graveyard to your hand. Exile Praetor's Counsel. " +
        "You have no maximum hand size for the rest of the game."

    spell {
        selfExile()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD))
            toHand(cards)
        } then
            Effects.RemoveMaximumHandSize()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "88"
        artist = "Daarken"
        flavorText = "As the Phyrexian contagion corroded Karn's body, the praetors whispered " +
            "psalms to corrupt his mind."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b67c8bea-d4c9-4759-8a37-10546b234472.jpg?1783941374"
    }
}
