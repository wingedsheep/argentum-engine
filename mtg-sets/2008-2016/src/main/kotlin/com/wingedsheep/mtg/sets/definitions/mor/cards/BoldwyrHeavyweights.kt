package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Boldwyr Heavyweights
 * {2}{R}{R}
 * Creature — Giant Warrior
 * 8/8
 * Trample
 * When this creature enters, each opponent may search their library for a creature card and put it
 * onto the battlefield. Then each player who searched their library this way shuffles.
 *
 * The Old-Growth Dryads shape: [Effects.ForEachPlayer] over [Player.EachOpponent] rebinds
 * `Player.You` to each opponent, and the [Effects.May] is that opponent's choice — a player who
 * declines neither searches nor shuffles. Each searcher shuffles right after their own search
 * rather than after every opponent has searched, as Weird Harvest's "then shuffle" does; no
 * decision or information sits between the two, so the order is unobservable.
 */
val BoldwyrHeavyweights = card("Boldwyr Heavyweights") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 8
    toughness = 8
    oracleText = "Trample\nWhen this creature enters, each opponent may search their library for a creature card " +
        "and put it onto the battlefield. Then each player who searched their library this way shuffles."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Creature,
                    count = 1,
                    destination = SearchDestination.BATTLEFIELD
                ),
                prompt = "Search your library for a creature card and put it onto the battlefield?"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Wayne Reynolds"
        flavorText = "Even if giants bring nothing else on a journey, they bring attention."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88d90bc4-7f70-4203-b554-800c70c775ef.jpg?1783942788"
    }
}
