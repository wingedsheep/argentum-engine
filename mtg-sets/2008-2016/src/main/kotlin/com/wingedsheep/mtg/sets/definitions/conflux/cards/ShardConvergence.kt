package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Shard Convergence — Conflux #91
 * {3}{G} · Sorcery
 *
 * Search your library for a Plains card, an Island card, a Swamp card, and a Mountain card.
 * Reveal those cards, put them into your hand, then shuffle.
 *
 * One search (one library-searched event), four "up to one" picks — the Gem of Becoming shape.
 * Each pick matches the land *subtype* (`Any.withSubtype`), so nonbasic cards with the subtype
 * qualify; each chooses from the previous pick's remainder, so a dual land fills only one slot,
 * while a second copy can fill another (2009-02-01 rulings). Any slot may come up empty.
 */
val ShardConvergence = card("Shard Convergence") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for a Plains card, an Island card, a Swamp card, and a Mountain card. " +
        "Reveal those cards, put them into your hand, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any), search = true)
            val plains = chooseUpToSplit(
                1, from = library,
                filter = GameObjectFilter.Any.withSubtype(Subtype.PLAINS),
                prompt = "Search your library for a Plains card",
                selectedLabel = "Put into your hand"
            )
            val island = chooseUpToSplit(
                1, from = plains.remainder,
                filter = GameObjectFilter.Any.withSubtype(Subtype.ISLAND),
                prompt = "Search your library for an Island card",
                selectedLabel = "Put into your hand"
            )
            val swamp = chooseUpToSplit(
                1, from = island.remainder,
                filter = GameObjectFilter.Any.withSubtype(Subtype.SWAMP),
                prompt = "Search your library for a Swamp card",
                selectedLabel = "Put into your hand"
            )
            val mountain = chooseUpTo(
                1, from = swamp.remainder,
                filter = GameObjectFilter.Any.withSubtype(Subtype.MOUNTAIN),
                prompt = "Search your library for a Mountain card",
                selectedLabel = "Put into your hand"
            )
            toHand(plains.selected, revealed = true)
            toHand(island.selected, revealed = true)
            toHand(swamp.selected, revealed = true)
            toHand(mountain, revealed = true)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Vance Kovacs"
        flavorText = "Alara is broken no more."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/285beca0-4876-426f-a4b4-ecefe79ad55d.jpg?1783942472"
        ruling("2009-02-01", "You don't have to find all four cards.")
        ruling(
            "2009-02-01",
            "Shard Convergence checks for cards with the subtypes Plains, Island, Swamp, and Mountain, not for cards with those names. You may find nonbasic land cards this way, as long as they have appropriate subtypes."
        )
        ruling(
            "2009-02-01",
            "You may find \"dual lands\" with Shard Convergence. The Plains card you find, for example, can have a second subtype. What subtypes it has won't impact what other cards you can find. For example, you may find a Hallowed Fountain (which has subtypes Plains and Island) as the Plains card, and another Hallowed Fountain as the Island card."
        )
    }
}
