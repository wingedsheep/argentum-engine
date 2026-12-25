package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Reprocess = card("Reprocess") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Sacrifice any number of artifacts, creatures, and/or lands. Draw a card for each permanent " +
        "sacrificed this way."

    spell {
        effect = Effects.Pipeline {
            val choices = gather(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land, player = Player.You)
            val selected = chooseAnyNumber(choices)
            sacrifice(selected)
            run(Effects.DrawCards(DynamicAmounts.permanentsSacrificedThisWay()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Mark Tedin"
        flavorText = "Everything will find its use in Phyrexia. Eventually."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/569408b3-43c8-4cb1-a70f-15ab2aeaf8ed.jpg?1783946339"
        ruling("2004-10-04", "You can sacrifice zero permanents if you want to.")
    }
}
