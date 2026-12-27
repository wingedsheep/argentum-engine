package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Flusterstorm reprint in Modern Horizons. Canonical [com.wingedsheep.sdk.model.CardDefinition]
 * lives in Commander 2011's `cards/` package; this file contributes only presentation data.
 */
val FlusterstormReprint = Printing(
    oracleId = "86bf58f2-7f25-4e10-b797-25e0e8e67769",
    name = "Flusterstorm",
    setCode = "MH1",
    collectorNumber = "255",
    scryfallId = "46a00405-13ad-4531-9bfb-fea0ca57f196",
    artist = "Chris Rallis",
    imageUri = "https://cards.scryfall.io/normal/front/4/6/46a00405-13ad-4531-9bfb-fea0ca57f196.jpg?1783933062",
    releaseDate = "2019-06-14",
    rarity = Rarity.RARE,
    inBooster = false, // Buy-a-Box promo
)
