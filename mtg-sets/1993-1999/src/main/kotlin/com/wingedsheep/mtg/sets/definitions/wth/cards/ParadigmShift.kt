package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParadigmShift = card("Paradigm Shift") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile all cards from your library. Then shuffle your graveyard into your library."

    spell {
        effect = Effects.Pipeline {
            exile(gather(Zone.LIBRARY))
            run(Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Cliff Nielsen"
        flavorText = "\"Barrin always said that reality is relative. 'The world,' he cautioned, 'is but pieces of one's perception.'\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e64a17a8-091d-4029-908e-31d6a050b479.jpg?1783946743"
        ruling("2013-07-01", "This card won’t be put into your graveyard until after it’s finished resolving, which means it won’t be shuffled into your library as part of its own effect.")
    }
}
