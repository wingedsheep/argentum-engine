package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val NaturesResurgence = card("Nature's Resurgence") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player draws a card for each creature card in their graveyard."

    spell {
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst, Effects.DrawCards(DynamicAmounts.creatureCardsInYourGraveyard())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Scott M. Fischer"
        flavorText = "Spring follows winter\n—Elvish expression meaning \"all things pass\""
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2df9fb85-f7fa-4617-87bd-4d457c830f46.jpg?1783946718"
    }
}
