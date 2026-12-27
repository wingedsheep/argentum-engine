package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoonwingMoth = card("Moonwing Moth") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "{W}: This creature gets +0/+1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Franz Vohwinkel"
        flavorText = "\"Night wings sprinkled with dust Of a thousand soldiers dead And a thousand cities fallen.\"\n—Snow-Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f646ed53-c323-4f84-b8c9-39e31da1aca8.jpg?1783944169"
    }
}
