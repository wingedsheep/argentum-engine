package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

val Foresight = card("Foresight") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search your library for three cards, exile them, then shuffle.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val cards = chooseExactly(3, library, prompt = "Search your library for three cards to exile")
            exile(cards)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        } then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29a"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a12e624c-8879-4e60-a1be-286abc5e0106.jpg?1783947195"
    }
}
