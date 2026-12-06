package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Surreal Memoir — Rise of the Eldrazi #167 (canonical printing)
 * {3}{R} · Sorcery
 *
 * Return an instant card at random from your graveyard to your hand.
 * Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your
 * next upkeep, you may cast this card from exile without paying its mana cost.)
 *
 * The random pick is made at resolution among the instant cards then in your graveyard; with none,
 * the spell does nothing (and still rebounds).
 */
val SurrealMemoir = card("Surreal Memoir") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Return an instant card at random from your graveyard to your hand.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        effect = Effects.Pipeline {
            val instants = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Instant))
            val chosen = chooseRandom(1, from = instants)
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e9108d6-d103-47f5-98ed-0d0d7564d328.jpg?1783941970"
    }
}
