package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArgivianRestoration = card("Argivian Restoration") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return target artifact card from your graveyard to the battlefield."

    spell {
        val artifact = target(TargetFilter.ArtifactInYourGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Roger Raupp"
        flavorText = "\"The Argivian University taught me two things: always look to the past, and never dismiss what appears useless.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f1a9d35-1b2a-44a2-9bbc-8529a7487905.jpg?1783946743"
    }
}
