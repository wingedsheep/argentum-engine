package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScourTheDesert = card("Scour the Desert") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target creature card from your graveyard. Create X 1/1 white Bird creature tokens with flying, where X is the exiled card's toughness."

    spell {
        val x = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline {
            val toughness = storeNumber(DynamicAmounts.toughnessOf(x))
            run(Effects.Exile(x))
            run(Effects.CreateToken(
                count = toughness.amount,
                power = 1, toughness = 1,
                creatureTypes = setOf("Bird"),
                colors = setOf(Color.WHITE),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/f/e/fe8e40dd-f435-4abc-a3e8-fd3d3a94e910.jpg?1783926593"
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Tyler Walpole"
        flavorText = "Even in the most barren wastelands, every death feeds more life."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b87d368f-e1e0-41ab-9da0-f07c01c8ae38.jpg?1783926885"
        ruling("2021-06-18", "Scour the Desert checks the exiled card's toughness in the graveyard, not what it is in exile.")
    }
}
