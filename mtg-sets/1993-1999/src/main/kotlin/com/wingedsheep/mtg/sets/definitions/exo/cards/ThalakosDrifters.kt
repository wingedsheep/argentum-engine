package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThalakosDrifters = card("Thalakos Drifters") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Thalakos"
    power = 3
    toughness = 3
    oracleText = "Discard a card: This creature gains shadow until end of turn. (It can block or be blocked by only " +
        "creatures with shadow.)"

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.GrantKeyword(Keyword.SHADOW, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Andrew Robinson"
        flavorText = "They drift in and out of shadow and ever on toward madness."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/468e13d2-6bd7-403c-8e2e-e00917b39597.jpg?1783946521"
        ruling("2004-10-04", "The reminder text is only accurate when this card has Shadow.")
    }
}
