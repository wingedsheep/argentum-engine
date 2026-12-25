package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TauntingKobold = card("Taunting Kobold") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kobold"
    power = 0
    toughness = 1
    oracleText = "Haste\n" +
        "Whenever this creature attacks, goad target creature an opponent controls. (Until your next turn, " +
        "that creature attacks each combat if able and attacks a player other than you if able.)"

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "199"
        artist = "John Thacker"
        flavorText = "Pozo's heart was full of courage, right up until it was full of elven steel."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87149c2a-503b-46e0-9a7f-cc40a9507883.jpg?1783922729"
    }
}
