package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Vampiric Tutor
 * {B}
 * Instant
 * Search your library for a card, then shuffle and put that card on top. You lose 2 life.
 */
val VampiricTutor = card("Vampiric Tutor") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Search your library for a card, then shuffle and put that card on top. You lose 2 life."
    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            // CR 701.23d requires a card if the library is nonempty.
            val found = chooseExactly(1, from = library, prompt = "Choose a card to put on top of your library")
            run(Effects.ShuffleLibrary())
            toLibraryTop(found)
            run(EmitLibrarySearchedEventEffect)
        } then Effects.LoseLife(2, EffectTarget.Controller)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Gary Leach"
        flavorText = "\"I write upon clean white parchment with a sharp quill and the blood of my students, divining their secrets.\"\n—Shauku, Endbringer"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a07cba3-2e8d-48ec-a6f8-4d2edfcd833d.jpg"
        ruling("2016-06-08", "The \"shuffle and put the card on top\" is a single action. If an effect causes the top card of the library to be face up, the second card down is not revealed.")
    }
}
