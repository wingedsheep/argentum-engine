package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChaosMutation = card("Chaos Mutation") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Exile any number of target creatures controlled by different players. For each creature exiled " +
        "this way, its controller reveals cards from the top of their library until they reveal a creature " +
        "card, puts that card onto the battlefield, then puts the rest on the bottom of their library in a " +
        "random order."

    spell {
        targets(TargetFilter.Creature, unlimited = true, differentControllers = true)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val controllers = captureControllers(chosen)
            exile(chosen)
            forEachPlayer(controllers.asPlayers) {
                val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(revealed)
                move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                toLibraryBottom(exclude(revealed, creature), order = CardOrder.Random)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111★"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59a06bf6-20c9-4b48-893c-7d0edbea8f97.jpg?1783920860"
        ruling("2022-10-07", "The phrase \"target creatures controlled by different players\" means that no two targets may be controlled by the same player.")
    }
}
