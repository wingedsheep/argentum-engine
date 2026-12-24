package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val MurmursFromBeyond = card("Murmurs from Beyond") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "Reveal the top three cards of your library. An opponent chooses one of them. Put that card into " +
        "your graveyard and the rest into your hand."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(3), revealed = true)
            val choice = chooseExactlySplit(1, from = revealed, chooser = Chooser.Opponent)
            toGraveyard(choice.selected)
            toHand(choice.remainder)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Paolo Parente"
        flavorText = "Like pools of fog that hid treacherous rocks from sailors' eyes, so too were the hands of the kami."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa70562c-8e1e-44d0-b46c-ccd791be6644.jpg?1783944162"
    }
}
