package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.references.Player

val GiftOfPerfection = card("Gift of Perfection") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each opponent reveals cards from the top of their library until they reveal a creature card. " +
        "Assimilate one of the creature cards revealed this way. Then each opponent puts the other cards " +
        "they revealed this way on the bottom of their library in a random order. (To assimilate a card, " +
        "put it onto the battlefield under your control with a +1/+1 counter. It's a Borg artifact " +
        "creature and loses all other creature types.)"

    spell {
        effect = Effects.Pipeline {
            val seen = collectFrom(Player.EachOpponent) {
                val (_, cards) = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(cards)
                cards
            }
            val creature = chooseExactly(1, seen, filter = GameObjectFilter.Creature)
            move(
                creature, CardDestination.ToZone(Zone.BATTLEFIELD),
                addCounterType = CounterType.PLUS_ONE_PLUS_ONE,
                entersWith = EntersWithCharacteristics.assimilated()
            )
            val rest = exclude(seen, creature)
            forEachPlayer(Player.EachOpponent) {
                toLibraryBottom(filter(rest, GameObjectFilter.Any.ownedByYou()), order = CardOrder.Random)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7589eda0-0a0b-4372-9cee-ea379d6a6f61.jpg?1793020918"
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
