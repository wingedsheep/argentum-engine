package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val SealedFate = card("Sealed Fate") {
    manaCost = "{X}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Look at the top X cards of target opponent's library. Exile one of those cards and put the rest " +
        "back on top of that player's library in any order."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue(), t.asPlayer))
            val (chosen, rest) = chooseExactlySplit(1, top, prompt = "Choose a card to exile")
            exile(chosen, t.asPlayer)
            toLibraryTop(rest, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "282"
        artist = "Terese Nielsen"
        flavorText = "It's good to know more about your enemy's fate than your enemy does."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36cf9da8-f078-4f6e-8077-bb24a7ed487f.jpg?1783947048"
        ruling("2004-10-04", "The controller of this spell decides the order of the cards on the library.")
    }
}
