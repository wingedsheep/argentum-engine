package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SkyshroudArcher = card("Skyshroud Archer") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature with flying gets -1/-1 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.ModifyStats(-1, -1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Jeff Miracola"
        flavorText = "In Rath, arrows are guided not by virtue but by necessity."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/485aeabb-4a9b-4d88-80ad-83e31da6804b.jpg?1783946549"
    }
}
