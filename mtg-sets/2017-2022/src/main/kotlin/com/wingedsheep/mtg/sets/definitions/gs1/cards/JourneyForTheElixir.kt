package com.wingedsheep.mtg.sets.definitions.gs1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

val JourneyForTheElixir = card("Journey for the Elixir") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library and graveyard for a basic land card and a card named Jiang Yanggu, reveal them, put them into your hand, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val pool = gather(CardSource.FromMultipleZones(listOf(Zone.LIBRARY, Zone.GRAVEYARD), Player.You), search = true)
            val land = chooseUpTo(1, filter(pool, GameObjectFilter.BasicLand), prompt = "Choose a basic land card")
            val walker = chooseUpTo(1, filter(pool, GameObjectFilter.Any.named("Jiang Yanggu")), prompt = "Choose Jiang Yanggu")
            toHand(land, revealed = true)
            toHand(walker, revealed = true)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Qiu De En"
        flavorText = "\"As my hands touched it, I realized that I had not found it—it had been leading me here.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3da5b115-84b5-4eb3-bbef-e5024601ebc8.jpg?1783934623"
    }
}
