package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TimeBendsToMyWill = card("Time Bends to My Will") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, take an extra turn after this one. Skip the untap step of that turn."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.TakeExtraTurn(skipUntapStep = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "357"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c57f6885-227a-4023-b1cf-7bfdf8a8f12a.jpg?1783909530"
    }
}
