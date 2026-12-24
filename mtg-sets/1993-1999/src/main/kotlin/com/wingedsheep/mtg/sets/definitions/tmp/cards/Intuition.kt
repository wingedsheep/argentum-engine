package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

val Intuition = card("Intuition") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Search your library for three cards and reveal them. Target opponent chooses one. Put that card " +
        "into your hand and the rest into your graveyard. Then shuffle."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val cards = chooseExactly(3, library)
            reveal(cards)
            val (chosen, rest) = chooseExactlySplit(1, cards, chooser = Chooser.TargetPlayer)
            toHand(chosen)
            toGraveyard(rest)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "April Lee"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c99f6785-e5a1-4fdc-9fb5-e1a372e7e848.jpg?1783946654"
        ruling("2006-07-15", "Targets an opponent. You choose an opponent during announcement. If you can’t target an opponent, you can’t cast this card.")
    }
}
