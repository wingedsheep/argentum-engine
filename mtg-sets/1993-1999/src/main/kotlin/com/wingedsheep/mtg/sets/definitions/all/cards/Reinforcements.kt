package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Reinforcements = card("Reinforcements") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put up to three target creature cards from your graveyard on top of your library."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, count = 3, optional = true)
        effect = Effects.Pipeline {
            toLibraryTop(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12a"
        artist = "Diana Vick"
        flavorText = "\"We aided the Balduvians once before. They need but ask and we shall do so again.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d734086b-a0fb-4504-96e5-89842aa587b3.jpg?1783947201"
        ruling("2004-10-04", "You have to show which creature cards you put on top of your library, but not the order you put them there.")
    }
}
