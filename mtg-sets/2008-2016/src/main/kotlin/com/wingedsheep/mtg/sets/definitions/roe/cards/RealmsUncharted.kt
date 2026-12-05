package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Realms Uncharted — Rise of the Eldrazi #206
 * {2}{G} · Instant
 *
 * Search your library for up to four land cards with different names and reveal them. An
 * opponent chooses two of those cards. Put the chosen cards into your graveyard and the rest into
 * your hand. Then shuffle.
 *
 * Gifts Ungiven's pipeline restricted to lands, with an untargeted opponent ([Chooser.Opponent] —
 * with several opponents, the caster picks which one). The split clamps to what was found, so
 * with one or two lands revealed they all go to the graveyard (ruling).
 */
val RealmsUncharted = card("Realms Uncharted") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Search your library for up to four land cards with different names and reveal " +
        "them. An opponent chooses two of those cards. Put the chosen cards into your graveyard " +
        "and the rest into your hand. Then shuffle."

    spell {
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land),
                search = true
            )
            val found = chooseUpTo(
                4,
                from = searchable,
                restrictions = listOf(SelectionRestriction.OnePerCardName),
                prompt = "Search for up to four land cards with different names"
            )
            reveal(found)
            val (toGraveyardCards, toHandCards) = chooseExactlySplit(
                2,
                from = found,
                chooser = Chooser.Opponent,
                selectedLabel = "Graveyard",
                remainderLabel = "Hand",
                prompt = "Choose two of the revealed lands. Those go into their owner's graveyard; " +
                    "the rest go into their hand."
            )
            toGraveyard(toGraveyardCards)
            toHand(toHandCards)
            run(Effects.ShuffleLibrary())
            // CR 701.23 — the search happened whether or not anything was found.
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "206"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8967ceff-9e25-46da-926b-e05f4ee98325.jpg?1783941959"
        ruling(
            "2010-06-15",
            "You may reveal fewer than four land cards if you like. If you reveal one or two cards, " +
                "those cards are put into your graveyard. If you reveal three cards, an opponent will " +
                "choose two of those cards and you’ll put them into your graveyard; the remaining " +
                "revealed card is put into your hand."
        )
    }
}
