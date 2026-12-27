package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChildOfThorns = card("Child of Thorns") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Jeff Easley"
        flavorText = "\"The soratami scoff at the perils of Jukai, calling the forest an 'unruly garden.' Perhaps we should send them a rose such as this.\"\n—Dokai, Weaver of Life"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b32c342f-ee1a-461c-9082-d2f6d9412f54.jpg?1783944185"
    }
}
