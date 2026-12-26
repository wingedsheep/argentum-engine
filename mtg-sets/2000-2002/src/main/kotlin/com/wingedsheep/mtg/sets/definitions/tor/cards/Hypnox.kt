package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Hypnox — Torment #64
 * {8}{B}{B}{B} · Creature — Nightmare Horror · 8/8
 *
 * Flying
 * When this creature enters, if you cast it from your hand, exile all cards from target opponent's
 * hand.
 * When this creature leaves the battlefield, return the exiled cards to their owner's hand.
 *
 * Two separate linked triggers (CR 607.2a), as on [FacelessButcher]. If Hypnox leaves before the first
 * resolves, the second finds nothing; the intervening "if" still holds, read from last known
 * information (CR 603.4, 608.2h), so the hand is exiled for good.
 */
val Hypnox = card("Hypnox") {
    manaCost = "{8}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 8
    toughness = 8
    oracleText = "Flying\n" +
        "When this creature enters, if you cast it from your hand, exile all cards from target opponent's hand.\n" +
        "When this creature leaves the battlefield, return the exiled cards to their owner's hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
            exile(hand, opponent.asPlayer, linkToSource = true)
        }
        description = "When this creature enters, if you cast it from your hand, exile all cards from target " +
            "opponent's hand."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileToHand()
        description = "When this creature leaves the battlefield, return the exiled cards to their owner's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e0e53a1-11d5-4975-b698-8b5d72d241f0.jpg?1783945156"
        ruling(
            "2013-09-20",
            "If a creature (such as Clone) enters the battlefield as a copy of this creature, the copy's " +
                "\"enters-the-battlefield\" ability will still trigger as long as you cast that creature " +
                "spell from your hand."
        )
    }
}
