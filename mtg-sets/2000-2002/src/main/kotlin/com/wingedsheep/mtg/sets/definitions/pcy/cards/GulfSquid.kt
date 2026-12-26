package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GulfSquid = card("Gulf Squid") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Squid Beast"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, tap all lands target player controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Patterns.Group.tapAll(GroupFilter(GameObjectFilter.Land.targetPlayerControls(t)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Wayne England"
        flavorText = "If it could capture the power it wastes, it would be invincible."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf424982-a0ab-4db9-8889-f3cef10966c6.jpg?1783945792"
    }
}
