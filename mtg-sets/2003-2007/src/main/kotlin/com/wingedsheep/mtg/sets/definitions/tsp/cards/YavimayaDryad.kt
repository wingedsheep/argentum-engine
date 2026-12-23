package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Yavimaya Dryad
 * {1}{G}{G}
 * Creature — Dryad
 * 2/1
 * Forestwalk
 * When this creature enters, you may search your library for a Forest card, put it onto the
 * battlefield tapped under target player's control, then shuffle.
 *
 * `Patterns.Library.searchLibrary` always puts the card under the searcher's control, so the search
 * is spelled out here with the target player as the destination.
 */
val YavimayaDryad = card("Yavimaya Dryad") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 2
    toughness = 1
    oracleText = "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)\n" +
        "When this creature enters, you may search your library for a Forest card, put it onto the " +
        "battlefield tapped under target player's control, then shuffle."

    keywords(Keyword.FORESTWALK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Player)
        effect = Effects.May(
            Effects.Pipeline {
                val forests = gather(
                    CardSource.FromZone(
                        Zone.LIBRARY,
                        Player.You,
                        GameObjectFilter.Land.withSubtype(Subtype.FOREST)
                    ),
                    search = true
                )
                val found = chooseUpTo(
                    1,
                    from = forests,
                    prompt = "Search your library for a Forest card to put onto the battlefield tapped " +
                        "under target player's control",
                    selectedLabel = "Put onto the battlefield tapped"
                )
                move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.TargetPlayer, ZonePlacement.Tapped))
                run(Effects.ShuffleLibrary())
                run(EmitLibrarySearchedEventEffect)
            },
            descriptionOverride = "You may search your library for a Forest card, put it onto the " +
                "battlefield tapped under target player's control, then shuffle."
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "235"
        artist = "Rebecca Guay"
        flavorText = "The parched earth still shielded those few souls with the heart to call it home."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1b56d65-b1ac-4aa3-aee6-433770c3dfbc.jpg?1783943203"
        ruling("2021-03-19", "You can be the target of Yavimaya Dryad's triggered ability.")
    }
}
