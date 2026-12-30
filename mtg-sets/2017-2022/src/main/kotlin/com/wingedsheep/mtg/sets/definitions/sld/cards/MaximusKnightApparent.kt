package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val MaximusKnightApparent = card("Maximus, Knight Apparent") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "When Maximus enters, you may search your library for an Equipment card with mana value 2, reveal it, put it into your hand, then shuffle.\n" +
        "{1}, Sacrifice an artifact: You get {E}{E} (two energy counters)."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT).manaValue(2),
            count = 1,
            destination = SearchDestination.HAND,
            reveal = true,
            shuffleAfter = true,
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.GetEnergy(2)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2449"
        artist = "Ryan Valle"
        flavorText = "\"It is a knight's duty to better this fallen world.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2caf8e8-f98f-484f-b233-54ccf71ff9b9.jpg?1783904271"
    }
}
