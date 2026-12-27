package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ToucanPuffin = card("Toucan-Puffin") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, target creature you control gets +2/+0 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(2, 0, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Yuhong Ding"
        flavorText = "Though Sokka believed the toucan-puffins were gathering intel for the enemy, it's far more likely they were simply gathering nesting for their mates."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10dc44c7-634f-4210-9c22-ce9e8860568b.jpg?1783904831"
    }
}
