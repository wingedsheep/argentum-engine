package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PlotsThatSpanCenturies = card("Plots That Span Centuries") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, the next time you would set a scheme in motion, set three schemes in motion instead."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = VariantEffects.tripleNextScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "351"
        artist = "Septian Fajrianto"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20e45c7d-1ea4-4f4a-bb35-83dcf781256e.jpg?1783909543"
    }
}
