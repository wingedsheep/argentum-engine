package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val WelkinHawk = card("Welkin Hawk") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature dies, you may search your library for a card named Welkin Hawk, reveal that " +
        "card, put it into your hand, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Welkin Hawk"),
            destination = SearchDestination.HAND,
            reveal = true
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8166253c-c6ac-4b5e-9746-09ce3774c66b.jpg?1783946527"
        ruling("2004-10-04", "You do not have to find a Welkin Hawk card if you do not want to.")
    }
}
