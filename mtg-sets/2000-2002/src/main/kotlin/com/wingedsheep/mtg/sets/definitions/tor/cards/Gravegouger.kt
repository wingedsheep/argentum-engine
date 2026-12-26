package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gravegouger — Torment #62
 * {2}{B} · Creature — Nightmare Horror · 2/2
 *
 * When this creature enters, exile up to two target cards from a single graveyard.
 * When this creature leaves the battlefield, return the exiled cards to their owner's graveyard.
 *
 * Two separate linked triggers (CR 607.2a), as on [FacelessButcher]: if Gravegouger leaves before the
 * first resolves, the second finds nothing and the cards are exiled for good. A target that has left
 * the graveyard is skipped and the other is still exiled (CR 608.2b).
 */
val Gravegouger = card("Gravegouger") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, exile up to two target cards from a single graveyard.\n" +
        "When this creature leaves the battlefield, return the exiled cards to their owner's graveyard."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.CardInGraveyard, count = 2, optional = true, sameOwner = true)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.ChosenTargets)
            exile(cards, linkToSource = true)
        }
        description = "When this creature enters, exile up to two target cards from a single graveyard."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Patterns.Exile.returnLinkedExile(destination = CardDestination.ToZone(Zone.GRAVEYARD))
        description = "When this creature leaves the battlefield, return the exiled cards to their owner's " +
            "graveyard."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acfcd559-374e-4e6f-9333-2e5c855abff5.jpg?1783945157"
    }
}
