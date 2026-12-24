package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val GertAndOldLaceRunaways = card("Gert and Old Lace, Runaways") {
    manaCost = "{2}{R/G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Dinosaur Hero"
    power = 4
    toughness = 3
    oracleText = "Trample (This creature can deal excess combat damage to the player they're attacking.)\n" +
        "When Gert and Old Lace enter, you may discard a card. If you do, search your library for a basic " +
        "land card, reveal it, put it into your hand, then shuffle."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand, count = 1, destination = SearchDestination.HAND, reveal = true
        )))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "568"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e4030ce-1574-4d1d-969a-6aa8ce6b89c3.jpg?1783903094"
    }
}
