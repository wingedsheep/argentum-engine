package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WoollySpider = card("Woolly Spider") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 2
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever this creature blocks a creature with flying, this creature gets +0/+2 until end of turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.blocks(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.ModifyStats(0, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "279"
        artist = "Daniel Gelon"
        flavorText = "\"We need not fear the forces of the air; I've yet to see a Spider without an appetite.\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e10520b2-b5a7-4328-84c8-20443b6f588a.jpg?1783947469"
    }
}
