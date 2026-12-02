package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

/**
 * Praetor's Grasp — New Phyrexia #71
 * {1}{B}{B} · Sorcery
 *
 * The search names only a quantity, so a card must be found while the library has one (CR 701.23d).
 * The exile hides the card from its owner too (ruling), even one they had just scried; you searched
 * for it, so you keep looking at it.
 */
val PraetorsGrasp = card("Praetor's Grasp") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search target opponent's library for a card and exile it face down. Then that player shuffles. " +
        "You may play that card for as long as it remains exiled."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
            val found = chooseExactly(1, from = library, prompt = "Search your opponent's library for a card to exile")
            val exiled = moveTracked(
                found,
                CardDestination.ToZone(Zone.EXILE, opponent.asPlayer),
                faceDown = FaceDownMode.HIDDEN
            )
            run(Effects.ShuffleLibrary(opponent))
            run(EmitLibrarySearchedEventEffect)
            run(Effects.GrantMayPlayFromExile(exiled, expiry = MayPlayExpiry.Permanent))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Steve Argyle"
        flavorText = "Sheoldred weaves every thread of information into a noose to hang her enemies."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9588be49-d9b5-4491-a5a0-10bcadc9f8b3.jpg?1783941311"
        ruling("2011-06-01", "Other players, including the card's owner, can't look at the card while it remains exiled.")
        ruling(
            "2011-06-01",
            "Playing a card exiled with Praetor's Grasp follows all the normal rules for playing that card. " +
                "You must pay its costs, and you must follow all timing restrictions, for example."
        )
    }
}
