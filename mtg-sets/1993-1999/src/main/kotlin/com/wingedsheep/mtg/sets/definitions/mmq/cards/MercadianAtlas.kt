package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MercadianAtlas = card("Mercadian Atlas") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "At the beginning of your end step, if you didn't play a land this turn, you may draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.YouPlayedLandThisTurn())
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "305"
        artist = "Dan Frazier"
        flavorText = "One may as well chart the clouds as try to map Mercadia."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00ad3531-399c-4897-b0ee-ad2a26445a17.jpg?1783945910"
        ruling("2004-10-04", "It only checks if you played a land. Putting a land onto the battlefield by using an effect of another card does not count as “playing a land”.")
    }
}
