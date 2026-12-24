package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DauthiTrapper = card("Dauthi Trapper") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dauthi Minion"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature gains shadow until end of turn. (It can block or be blocked by only " +
        "creatures with shadow.)"

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SHADOW, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Thomas M. Baxa"
        flavorText = "Merfolk tell their young of Dandân, humans of Rag Man. Dal tell tales of the Dauthi, and they are far worse."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d83770e-16ff-49c6-b4e7-eb7fc566eef8.jpg?1783946563"
    }
}
