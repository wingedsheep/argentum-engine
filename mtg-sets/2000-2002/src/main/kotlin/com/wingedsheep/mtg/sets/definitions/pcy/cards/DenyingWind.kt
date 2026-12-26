package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val DenyingWind = card("Denying Wind") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for up to seven cards and exile them. Then that player shuffles."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, t.asPlayer), search = true)
            val chosen = chooseUpTo(7, from = library, prompt = "Choose up to seven cards to exile")
            exile(chosen, t.asPlayer)
            run(Effects.ShuffleLibrary(t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Tony Szczudlo"
        flavorText = "\"The third wind of ascension is Eliminator, clearing Keld's path to victory.\"\n—*Keld Triumphant*"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15f236ce-41ad-4a49-a6f9-7853a2395a84.jpg?1783945793"
    }
}
