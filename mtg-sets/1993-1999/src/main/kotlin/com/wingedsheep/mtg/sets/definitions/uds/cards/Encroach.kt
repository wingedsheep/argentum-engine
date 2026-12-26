package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Encroach = card("Encroach") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. You choose a nonbasic land card from it. That player discards " +
        "that card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            reveal(hand)
            val land = chooseExactly(
                1, from = hand, filter = GameObjectFilter.NonbasicLand,
                prompt = "Choose a nonbasic land card to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(land, player = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "rk post & Mark Tedin"
        flavorText = "\"The rate of spread in this region is unacceptable. Start again.\"\n—Davvol, Evincar of Rath"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbd48dac-0a1a-49c4-8daf-11972b990454.jpg?1783946073"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
        ruling("2004-10-04", "You choose a land card that is not a basic land.")
    }
}
