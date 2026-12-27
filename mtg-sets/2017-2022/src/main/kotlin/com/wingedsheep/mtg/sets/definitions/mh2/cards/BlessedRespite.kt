package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BlessedRespite = card("Blessed Respite") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target player shuffles their graveyard into their library. Prevent all combat damage that would be dealt this turn."

    spell {
        val x = target(Targets.Player)
        effect = Patterns.Library.shuffleGraveyardIntoLibrary(x) then Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "150"
        artist = "Kim Sokol"
        flavorText = "\"Water the soil with blood, if you must. Eventually it must be tilled with forgiveness.\"\n—Greensleeves"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2217881d-26dc-44c0-81d8-8c78c44bc5f0.jpg?1783926836"
        ruling("2021-06-18", "You may cast Blessed Respite even if there are no cards in the target player's graveyard. If you do, they will still shuffle their library and combat damage will still be prevented.")
        ruling("2021-06-18", "If you target yourself with Blessed Respite, it will not be shuffled into your library. It will go to your graveyard after it resolves.")
    }
}
