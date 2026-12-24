package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OceanusDragon = card("Oceanus Dragon") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, tap target creature an opponent controls. Goad it. (Until your next " +
        "turn, that creature attacks each combat if able and attacks a player other than you if able.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Kari Christensen"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fda8b66-fdf1-43e9-9d65-60b991348aac.jpg?1783922781"
    }
}
