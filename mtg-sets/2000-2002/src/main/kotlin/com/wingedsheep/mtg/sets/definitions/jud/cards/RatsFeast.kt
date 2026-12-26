package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RatsFeast = card("Rats' Feast") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile X target cards from a single graveyard."

    spell {
        targets(TargetFilter.CardInGraveyard, exactly = DynamicAmounts.xValue(), sameOwner = true)
        effect = Effects.Pipeline {
            exile(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Bob Petillo"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b243ce02-4fff-444c-acc4-e1a199621a53.jpg"
    }
}
