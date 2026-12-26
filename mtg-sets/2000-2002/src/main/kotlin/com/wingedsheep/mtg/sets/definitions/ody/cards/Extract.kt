package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val Extract = card("Extract") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for a card and exile it. Then that player shuffles."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, t.asPlayer), search = true)
            exile(chooseExactly(1, library, prompt = "Choose a card to exile"), owner = t.asPlayer)
            run(Effects.ShuffleLibrary(t))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Matt Cavotta"
        flavorText = "To say Nixar had a splitting headache would be a bit of an understatement."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97f99a3d-d811-4666-aac8-5957068157dc.jpg?1783945260"
    }
}
