package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Time Reversal
 * {3}{U}{U}
 * Sorcery
 * Each player shuffles their hand and graveyard into their library, then draws seven cards. Exile Time Reversal.
 *
 * Timetwister's body (as Day's Undoing) — every player shuffles hand and graveyard into their library
 * before anyone draws seven — and `selfExile()` so the spell goes to exile instead of the graveyard.
 */
val TimeReversal = card("Time Reversal") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player shuffles their hand and graveyard into their library, then draws seven cards. " +
        "Exile Time Reversal."

    spell {
        selfExile()
        effect = Effects.ForEachPlayer(
            players = Player.Each,
            Effects.Pipeline {
                val handAndGraveyard = gather(
                    CardSource.FromMultipleZones(
                        zones = listOf(Zone.HAND, Zone.GRAVEYARD),
                        player = Player.You,
                    )
                )
                move(
                    handAndGraveyard,
                    CardDestination.ToZone(
                        Zone.LIBRARY,
                        Player.You,
                        ZonePlacement.Shuffled,
                    )
                )
            },
        ) then Effects.ForEachPlayer(Player.Each, Effects.DrawCards(7))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "75"
        artist = "Howard Lyon"
        flavorText = "\"Optimists see the world as they wish it to be. Pessimists see the world as it is. " +
            "Must these roles be mutually exclusive?\"\n—Evo Ragus"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/1468c851-b20e-4c78-9fcb-45e60b7149db.jpg?1783941821"
    }
}
