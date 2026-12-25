package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity

val ShardOfTheNightbringer = card("Shard of the Nightbringer") {
    manaCost = "{5}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — C'tan"
    power = 8
    toughness = 8
    oracleText = "Flying\n" +
        "Drain Life — When this creature enters, if you cast it, target opponent loses half their life, " +
        "rounded up. You gain life equal to the life lost this way."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        val t = target(Targets.Opponent)
        effect = Effects.DrainLife(DynamicAmounts.lifeTotal(t.asPlayer) divRoundedUp 2, from = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Pierre Loyvet"
        flavorText = "\"Aza'gorod, the Nightbringer. The embodiment of death. A killer of stars and of worlds.\"\n—Illuminor Szeras"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21e4140e-22b3-479f-a259-0f56ed02b8ad.jpg?1783920909"
    }
}
