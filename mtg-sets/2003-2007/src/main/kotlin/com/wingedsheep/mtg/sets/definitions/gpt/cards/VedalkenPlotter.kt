package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VedalkenPlotter = card("Vedalken Plotter") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, exchange control of target land you control and target land an " +
        "opponent controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val yours = target(TargetFilter.Land.youControl())
        val theirs = target(TargetFilter.Land.opponentControls())
        effect = Effects.ExchangeControl(yours, theirs)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Greg Staples"
        flavorText = "\"Fair? At what point in our negotiations did you convince yourself my goal was to be fair?\""
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a886154e-1b49-471c-9432-cf44a3b3c9f4.jpg?1783943514"
        ruling("2006-02-01", "If either land becomes an illegal target (or leaves the battlefield) before the ability resolves, the exchange won't happen. There's no way for you to gain a land without losing another one in the process.")
    }
}
