package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FitOfRage = card("Fit of Rage") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target creature gets +3/+3 and gains first strike until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, creature) then Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Douglas Shuler"
        flavorText = "\"Anger is fleeting; remorse is eternal.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09e7b9ec-90cf-4d23-af5e-48394398ff06.jpg?1783946726"
        ruling("2004-10-04", "The +3/+3 is also only until end of turn.")
    }
}
