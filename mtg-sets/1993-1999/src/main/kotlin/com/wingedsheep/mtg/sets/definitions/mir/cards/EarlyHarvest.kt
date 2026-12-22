package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val EarlyHarvest = card("Early Harvest") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target player untaps all basic lands they control."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.BattlefieldMatching(GameObjectFilter.BasicLand, player.asPlayer))
            run(Effects.TapCollection(lands, tap = false))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "213"
        artist = "Janine Johnston"
        flavorText = "\"Tonight we'll eat a farewell feast. Cold corn porridge is not enough. / Let's peel papayas, pineapples, and mangoes, drink coconut milk, / and bake bananas.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f4e18b5-baef-4fe9-807e-097b972c879f.jpg?1783947068"
    }
}
