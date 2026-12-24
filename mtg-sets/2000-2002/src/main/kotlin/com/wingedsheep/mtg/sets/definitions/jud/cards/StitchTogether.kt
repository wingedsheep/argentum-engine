package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StitchTogether = card("Stitch Together") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return target creature card from your graveyard to your hand.\n" +
        "Threshold — Return that card from your graveyard to the battlefield instead if there are seven or " +
        "more cards in your graveyard."

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Effects.PutOntoBattlefieldFromGraveyard(t),
            Effects.ReturnToHandFromGraveyard(t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b43c6172-2400-4038-8b8b-c62f2fbfce39.jpg?1783945121"
        ruling("2004-10-04", "Checks the number of cards in your graveyard when it starts resolving. You may drop below seven cards during resolution, but that won't stop it from resolving.")
    }
}
