package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val StuntedGrowth = card("Stunted Growth") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target player chooses three cards from their hand and puts them on top of their library in any " +
        "order."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer, GameObjectFilter.Any))
            val chosen = chooseExactly(
                3, from = hand, chooser = Chooser.TargetPlayer,
                prompt = "Choose three cards to put on top of your library"
            )
            toLibraryTop(chosen, player.asPlayer, CardOrder.OwnerChooses)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "266"
        artist = "NéNé Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c9b7393-eb35-4c99-bbf5-bcf924aa8ff3.jpg?1783947472"
    }
}
