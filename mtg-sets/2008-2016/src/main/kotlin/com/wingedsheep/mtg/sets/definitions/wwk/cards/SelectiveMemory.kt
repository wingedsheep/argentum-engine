package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Selective Memory
 * {3}{U}
 * Sorcery
 * Search your library for any number of nonland cards, exile them, then shuffle.
 *
 * Same unbounded-search pipeline as Iname, Death Aspect, with the found cards exiled instead of
 * put into the graveyard. `chooseAnyNumber` allows finding nothing.
 */
val SelectiveMemory = card("Selective Memory") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search your library for any number of nonland cards, exile them, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Nonland),
                search = true
            )
            val found = chooseAnyNumber(
                from = searchable,
                prompt = "Search your library for any number of nonland cards to exile",
            )
            exile(found)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Chippy"
        flavorText = "\"I of all people know that memory is not a safe place to hide valuables.\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/555063cc-99ad-4014-b17b-c4c6b40d2e81.jpg"
    }
}
