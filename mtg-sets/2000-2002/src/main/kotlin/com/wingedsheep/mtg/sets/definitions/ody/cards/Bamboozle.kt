package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val Bamboozle = card("Bamboozle") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player reveals the top four cards of their library. You choose two of those cards and put " +
        "them into that player's graveyard. Put the rest on top of their library in any order."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4, t.asPlayer), revealed = true)
            val picked = chooseExactlySplit(2, cards, prompt = "Choose two cards to put into that player's graveyard")
            toGraveyard(picked.selected, t.asPlayer)
            toLibraryTop(picked.remainder, player = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44012bb8-17b7-4b50-a796-662ef09bfc29.jpg?1783945264"
    }
}
