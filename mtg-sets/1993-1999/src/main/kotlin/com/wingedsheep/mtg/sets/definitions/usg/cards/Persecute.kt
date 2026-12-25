package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Persecute = card("Persecute") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose a color. Target player reveals their hand and discards all cards of that color."

    spell {
        val t = target(Targets.Player)
        effect = Effects.ChooseColorThen(Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            reveal(hand)
            val matching = gather(Zone.HAND, t.asPlayer, GameObjectFilter.Any.withChosenColor())
            discard(matching, player = t.asPlayer)
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "D. Alexander Gregory"
        flavorText = "\"My finest warrior was lost to the Phyrexians. I pray that Lady Selenia died honorably.\"\n—Radiant, archangel"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f8e2be6-124d-412e-be34-aa4495a83e02.jpg?1783946341"
        ruling("2004-10-04", "The color is chosen on resolution.")
    }
}
