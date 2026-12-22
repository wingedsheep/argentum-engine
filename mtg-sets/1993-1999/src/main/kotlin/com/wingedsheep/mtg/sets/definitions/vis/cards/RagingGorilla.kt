package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RagingGorilla = card("Raging Gorilla") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ape"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature blocks or becomes blocked, it gets +2/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        effect = Effects.ModifyStats(2, -2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Tom Kyffin"
        flavorText = "\"Every temper tantrum makes another angry gorilla.\"\n—Femeref children's myth"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07c284ce-33b8-4fb2-9dd9-4c477bedc774.jpg?1783946987"
    }
}
