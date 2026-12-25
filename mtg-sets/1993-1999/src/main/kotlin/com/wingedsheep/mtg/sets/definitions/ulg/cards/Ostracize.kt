package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val Ostracize = card("Ostracize") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a creature card from it. That player discards that " +
        "card."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val creature = chooseExactly(
                1, from = hand, chooser = Chooser.Controller,
                filter = GameObjectFilter.Creature,
                prompt = "Choose a creature card to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(creature, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Chippy"
        flavorText = "Kerrick was to find that some borders can never be crossed."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b00193a-84ae-4465-943d-01e3d5fa9aca.jpg?1783946241"
    }
}
