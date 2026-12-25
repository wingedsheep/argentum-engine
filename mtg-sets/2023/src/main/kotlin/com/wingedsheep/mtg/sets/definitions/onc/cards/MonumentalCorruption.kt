package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MonumentalCorruption = card("Monumental Corruption") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player draws X cards and loses X life, where X is the number of artifacts you control."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val artifacts = storeNumber(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())
            run(Effects.DrawCards(artifacts.amount, t))
            run(Effects.LoseLife(artifacts.amount, t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Sergey Glushakov"
        flavorText = "\"Funny, I always thought the Phyrexians were a heartless lot.\"\n—Kaya"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2da97319-de80-4d71-82fc-715109cf8e2c.jpg?1783918155"
    }
}
