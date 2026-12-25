package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Fugue = card("Fugue") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards three cards."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Randy Gallegos"
        flavorText = "\"My ship . . . ,\" Sisay mumbled. \"Intact,\" Gerrard reassured her, \"which is more than I can say for you, my friend.\" Sisay laughed despite the pain."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1629cd63-95aa-40b6-aa57-7fb88f569e59.jpg?1783946517"
    }
}
