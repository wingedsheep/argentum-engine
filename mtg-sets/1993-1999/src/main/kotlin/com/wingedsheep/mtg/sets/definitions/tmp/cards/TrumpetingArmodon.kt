package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TrumpetingArmodon = card("Trumpeting Armodon") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 3
    toughness = 3
    oracleText = "{1}{G}: Target creature blocks this creature this turn if able."

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val t = target(TargetFilter.Creature)
        effect = Effects.ForceBlock(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "262"
        artist = "Gary Leach"
        flavorText = "These are its last days. But it will not go quietly."
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38f94fd1-6f85-41ad-9674-f05cc893324f.jpg?1783946611"
    }
}
