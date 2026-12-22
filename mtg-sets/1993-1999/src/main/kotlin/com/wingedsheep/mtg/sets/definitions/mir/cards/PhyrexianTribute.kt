package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PhyrexianTribute = card("Phyrexian Tribute") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice two creatures.\n" +
        "Destroy target artifact."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature, count = 2))

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "John Matson"
        flavorText = "\"In your final breath you still have something to offer Phyrexia.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfc55d48-6d6f-429d-8281-e66a9996d574.jpg?1783947090"
    }
}
