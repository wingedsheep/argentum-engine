package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FolkOfAnHavva = card("Folk of An-Havva") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks, it gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87a"
        artist = "Julie Baroh"
        flavorText = "\"This town's only for good folk. The rest can go to the city.\"\n—Joskun, An-Havva Constable"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f4a595e-51f6-4e84-aa3a-5d9c18dc8b3f.jpg?1783947280"
    }
}
