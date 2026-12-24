package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SouthernPaladin = card("Southern Paladin") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "{W}{W}, {T}: Destroy target red permanent."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap)
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.withColor(Color.RED)))
        effect = Effects.Destroy(permanent)
        description = "{W}{W}, {T}: Destroy target red permanent."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Douglas Shuler"
        flavorText = "\"Look to the south; there you will find peace and serenity.\"\n—*The Book of Tal*"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a3c94a1-8455-4521-a0d5-ee2982527b89.jpg?1783946745"
    }
}
