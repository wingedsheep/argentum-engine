package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CaptiveFlame = card("Captive Flame") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{R}: Target creature gets +1/+0 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Keith Garletts"
        flavorText = "\"Kills and cooks your food in one easy stroke.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53fd2142-b41b-4456-9b76-bb83ba91e6be.jpg?1783944149"
    }
}
