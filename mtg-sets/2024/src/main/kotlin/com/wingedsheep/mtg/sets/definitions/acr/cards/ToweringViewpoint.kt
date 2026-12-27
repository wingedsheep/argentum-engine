package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ToweringViewpoint = card("Towering Viewpoint") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender, reach\n" +
        "Leap of Faith — {3}: Target creature gains flying until end of turn."

    keywords(Keyword.DEFENDER, Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Lixin Yin"
        flavorText = "The leap of faith is a sacred rite of the Assassins—it strengthens their resolve and purges fear from their hearts."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d19115bf-562c-4bef-967d-52ec1e54c82e.jpg?1783910964"
        ruling("2024-07-05", " ")
    }
}
