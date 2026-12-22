package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JamuraanLion = card("Jamuraan Lion") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat"
    power = 3
    toughness = 1
    oracleText = "{W}, {T}: Target creature can't block this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantBlock(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Stuart Griffin"
        flavorText = "The lion blinked\n—Femeref expression meaning \"situation avoided\""
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfc681f5-9fff-48b6-98d9-e85c85e582a3.jpg?1783947006"
    }
}
