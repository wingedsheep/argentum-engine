package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser

val SearchForSurvivors = card("Search for Survivors") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Reorder your graveyard at random. An opponent chooses a card at random in your graveyard. If it's " +
        "a creature card, put it onto the battlefield. Otherwise, exile it."

    spell {
        effect = Effects.Pipeline {
            // Shuffling the pile also reorders its cards in their graveyard slots.
            // The opponent's random pick is a separate draw from that shuffled pile.
            val graveyard = shufflePile(listOf(gather(Zone.GRAVEYARD)))
            val chosen = chooseRandom(1, from = graveyard, chooser = Chooser.Opponent)
            val (creature, other) = filterSplit(chosen, GameObjectFilter.Creature)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            exile(other)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Mark Romanoski"
        flavorText = "There's no rest for a Keldon."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f19a1b5-48ba-44a9-b91f-2f628b223ffb.jpg?1783945776"
    }
}
