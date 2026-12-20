package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Living End — Time Spiral #115
 * Sorcery (no mana cost, black color indicator)
 * Suspend 3—{2}{B}{B}
 * Each player exiles all creature cards from their graveyard, then sacrifices all creatures they
 * control, then puts all cards they exiled this way onto the battlefield.
 *
 * Living Death with suspend: three batch moves, each simultaneous for every player. Only the cards
 * that reached exile in the first step come back, under their owners' control, so the creatures
 * sacrificed in between stay in the graveyard.
 */
val LivingEnd = card("Living End") {
    manaCost = ""
    colorIdentity = "B"
    colorIndicator = "B"
    typeLine = "Sorcery"
    oracleText = "Suspend 3—{2}{B}{B} (Rather than cast this card from your hand, pay {2}{B}{B} and exile it " +
        "with three time counters on it. At the beginning of your upkeep, remove a time counter. " +
        "When the last is removed, you may cast it without paying its mana cost.)\n" +
        "Each player exiles all creature cards from their graveyard, then sacrifices all creatures they " +
        "control, then puts all cards they exiled this way onto the battlefield."

    spell {
        effect = Effects.Pipeline {
            val graveyardCreatures = gather(
                CardSource.FromZone(zone = Zone.GRAVEYARD, player = Player.Each, filter = GameObjectFilter.Creature)
            )
            val exiled = moveTracked(graveyardCreatures, CardDestination.ToZone(Zone.EXILE))
            sacrifice(gather(GameObjectFilter.Creature, player = Player.Each))
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    keywordAbility(KeywordAbility.suspend("{2}{B}{B}", 3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3be0ff69-d9f3-4b81-b02f-1360e4064aff.jpg?1783943231"
        ruling(
            "2021-03-19",
            "While Living End is resolving, first each player exiles their graveyard at the same time, then each " +
                "player sacrifices all creatures they control at the same time, and finally each player puts their " +
                "exiled cards onto the battlefield at the same time."
        )
        ruling(
            "2021-03-19",
            "\"All cards they exiled this way\" refers only to the cards exiled in the first part of the effect. If a " +
                "replacement effect (such as that of Leyline of the Void) exiles any of the sacrificed creatures " +
                "instead of putting them into the graveyard, those cards aren't returned to the battlefield."
        )
    }
}
