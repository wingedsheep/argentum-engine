package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val ShatteredDreams = card("Shattered Dreams") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose an artifact card from it. That player discards " +
        "that card."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val chosen = chooseExactly(
                1, from = hand, filter = GameObjectFilter.Artifact,
                prompt = "Choose an artifact card to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(chosen, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Greg Staples"
        flavorText = "Victims are lucky if they remember ever having had what was lost."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eb957bd-99e4-431e-b163-c25e9b7850d9.jpg?1783944396"
    }
}
