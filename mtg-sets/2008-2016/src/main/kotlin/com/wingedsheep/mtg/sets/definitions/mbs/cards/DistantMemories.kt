package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Distant Memories
 * {2}{U}{U}
 * Sorcery
 * Search your library for a card, exile it, then shuffle. Any opponent may have you put that card
 * into your hand. If no player does, you draw three cards.
 *
 * The card is exiled face up, so each opponent sees it before choosing. A free-choice
 * [Effects.AnyPlayerMayChoose] over the caster's opponents in turn order: the first to accept puts
 * the exiled card into its owner's hand and nobody after them is asked. If every opponent declines,
 * the card stays exiled and the caster draws three.
 */
val DistantMemories = card("Distant Memories") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search your library for a card, exile it, then shuffle. Any opponent may have you put " +
        "that card into your hand. If no player does, you draw three cards."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
            val found = chooseExactly(1, from = library, prompt = "Search your library for a card")
            val exiled = moveTracked(found, CardDestination.ToZone(Zone.EXILE))
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
            run(Effects.AnyPlayerMayChoose(
                prompt = "Have your opponent put the exiled card into their hand? " +
                    "If no one does, they draw three cards.",
                consequence = Effects.Pipeline { toHand(exiled) },
                otherwise = Effects.DrawCards(3),
                eligiblePlayers = Player.EachOpponent,
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Karl Kopinski"
        flavorText = "\"The fleeting shadows of his primitive self have all but vanished.\"\n—Jin-Gitaxias, Core Augur"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/158da0aa-8317-498b-89ed-2f84317fe256.jpg?1783941389"

        ruling(
            "2011-06-01",
            "The card is exiled face up. Each opponent will know what the card is when deciding whether " +
                "to have you put it in your hand.",
        )
        ruling("2011-06-01", "If no opponent has you put the card into your hand, the card remains exiled.")
        ruling("2011-06-01", "In multiplayer formats, your opponents each make the decision in turn order.")
    }
}
