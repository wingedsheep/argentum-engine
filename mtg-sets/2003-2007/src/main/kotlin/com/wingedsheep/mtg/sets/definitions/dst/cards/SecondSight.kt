package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val SecondSight = card("Second Sight") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Look at the top five cards of target opponent's library, then put them back in any order.\n" +
        "• Look at the top five cards of your library, then put them back in any order.\n" +
        "Entwine {U} (Choose both if you pay the entwine cost.)"

    entwine("{U}")

    spell {
        entwineModal {
            mode("Look at the top five cards of target opponent's library and put them back in any order") {
                val opponent = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val looked = gather(CardSource.TopOfLibrary(5, opponent.asPlayer))
                    toLibraryTop(looked, opponent.asPlayer)
                }
            }
            mode("Look at the top five cards of your library and put them back in any order") {
                effect = Patterns.Library.lookAtTopAndReorder(count = 5)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24a07cdc-8335-45da-9ae2-3052193663ef.jpg?1783944446"
    }
}
