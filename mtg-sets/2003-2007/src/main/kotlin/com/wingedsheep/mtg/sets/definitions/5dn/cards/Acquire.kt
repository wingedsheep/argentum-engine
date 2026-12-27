package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Acquire = card("Acquire") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search target opponent's library for an artifact card and put that card onto the battlefield " +
        "under your control. Then that player shuffles."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val library = gather(
                CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer),
                search = true
            )
            val chosen = chooseUpTo(
                1, library, filter = GameObjectFilter.Artifact, showAllCards = true,
                prompt = "Search for an artifact card"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(opponent))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Daren Bader"
        flavorText = "Sometimes \"innovation\" means \"stealing another's secret before anyone else can.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/9/993957c7-5d61-4c98-826d-b657aed667e1.jpg?1783944407"
    }
}
