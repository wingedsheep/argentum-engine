package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NobleSteeds = card("Noble Steeds") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}{W}: Target creature gains first strike until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11a"
        artist = "Rebecca Guay"
        flavorText = "\"Only an animal born in the wild has sufficient heart to be a true Knight's steed.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45a35751-a232-40ba-a73b-d3ca7a44867d.jpg?1783947201"
    }
}
