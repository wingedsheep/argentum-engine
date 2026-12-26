package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Extortion = card("Extortion") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Look at target player's hand and choose up to two cards from it. That player discards those cards."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.LookAtHand(t))
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseUpTo(
                2, hand, prompt = "Choose up to two cards for that player to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(chosen, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Pete Venters"
        flavorText = "The enforcers make no effort to distinguish gold from flesh."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a66742db-4750-49ce-ad05-b825af7222c4.jpg?1783945953"
    }
}
