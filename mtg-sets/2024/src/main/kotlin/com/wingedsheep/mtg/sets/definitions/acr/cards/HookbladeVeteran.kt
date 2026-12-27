package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword

val HookbladeVeteran = card("Hookblade Veteran") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Assassin"
    power = 1
    toughness = 2
    oracleText = "During your turn, this creature has flying. (It can't be blocked except by creatures with flying or reach.)"

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = GrantKeyword(Keyword.FLYING, Filters.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "283"
        artist = "Borja Pindado"
        flavorText = "\"The standard Ottoman hookblade has two parts, you see—the hook, and the blade.\"\n—Yusuf Tazim"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/551d1f1e-8bc0-4196-8998-0aa7db23b388.jpg?1783910896"
    }
}
