package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val IcebergCancrix = card("Iceberg Cancrix") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Crab"
    power = 0
    toughness = 4
    oracleText = "Whenever another snow permanent you control enters, you may have target player mill two cards."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.snow().youControl()).enters()
        val player = target(Targets.Player)
        effect = Effects.May(Patterns.Library.mill(2, player))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Ravenna Tran"
        flavorText = "Its shell can withstand anything but a thaw."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d84b1444-a609-4c23-935d-fa25aef16179.jpg?1783933144"
    }
}
