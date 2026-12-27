package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val SinkIntoTakenuma = card("Sink into Takenuma") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Arcane"
    oracleText = "Sweep — Return any number of Swamps you control to their owner's hand. Target player discards a card for each Swamp returned this way."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype("Swamp")))
            val chosen = chooseAnyNumber(
                from = lands,
                prompt = "Return any number of Swamps you control to their owners' hands",
                useTargetingUI = true
            )
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            run(Patterns.Hand.discardCards(returned.count, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Pat Lee"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d519df1b-0c81-4d0d-85c6-2a288c6fa269.jpg?1783944151"
    }
}
