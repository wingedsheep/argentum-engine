package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder

val KavuHowler = card("Kavu Howler") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Kavu"
    power = 4
    toughness = 5
    oracleText = "When this creature enters, reveal the top four cards of your library. Put all Kavu cards revealed " +
        "this way into your hand and the rest on the bottom of your library in any order."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.revealTopPutAllMatchingToHand(
            count = 4,
            filter = GameObjectFilter.Any.withSubtype(Subtype("Kavu")),
            restOrder = CardOrder.ControllerChooses
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fdf502f-445d-4724-b7d0-8fdd5bf557a8.jpg?1783945340"
    }
}
