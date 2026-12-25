package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InsufferableBalladeer = card("Insufferable Balladeer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf Bard"
    power = 2
    toughness = 1
    oracleText = "Vicious Mockery — When this creature enters, target creature an opponent controls can't block " +
        "this turn. Goad it. (Until your next turn, that creature attacks each combat if able and attacks " +
        "a player other than you if able.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.CantBlock(t) then Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c7f401e-1403-49f8-a39e-1eed05b41c34.jpg?1783922737"
    }
}
