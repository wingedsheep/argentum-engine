package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RimeTender = card("Rime Tender") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Human Druid"
    power = 2
    toughness = 2
    oracleText = "{T}: Untap another target snow permanent."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Permanent.snow().other())
        effect = Effects.Untap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "176"
        artist = "Bastien L. Deharme"
        flavorText = "\"Fools view winter as the season of death because they cannot see the life underneath.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8ce0ab73-4df6-479f-8710-61ef87cce3b4.jpg?1783933093"
    }
}
