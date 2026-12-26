package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val HowlingWolf = card("Howling Wolf") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wolf"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you may search your library for up to three cards named Howling Wolf, " +
        "reveal them, put them into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.named("Howling Wolf"),
                count = 3,
                destination = SearchDestination.HAND,
                reveal = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "252"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7416c68a-5a6a-4d51-8dc7-5c62da81ec77.jpg?1783945924"
    }
}
