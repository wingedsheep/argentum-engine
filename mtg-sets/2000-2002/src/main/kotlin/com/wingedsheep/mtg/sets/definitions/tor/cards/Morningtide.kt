package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Morningtide — Torment #10
 * {1}{W} · Sorcery
 *
 * Exile all graveyards.
 *
 * Morningtide is still on the stack while the graveyards are exiled, so it ends up in its owner's
 * graveyard (CR 608.2n).
 */
val Morningtide = card("Morningtide") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile all graveyards."

    spell {
        effect = Effects.Pipeline {
            val graveyards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each))
            exile(graveyards)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a62e17a7-3602-45af-bdb6-fa5f2a9f1155.jpg?1783945169"
    }
}
