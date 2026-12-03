package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vedalken Infuser
 * {3}{U}
 * Creature — Vedalken Wizard
 * 1/4
 * At the beginning of your upkeep, you may put a charge counter on target artifact.
 */
val VedalkenInfuser = card("Vedalken Infuser") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 1
    toughness = 4
    oracleText = "At the beginning of your upkeep, you may put a charge counter on target artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.May(Effects.AddCounters(CounterType.CHARGE, 1, artifact))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Ryan Pancoast"
        flavorText = "\"All plans begin as dreams. I intend to awaken them.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e4f4db7-913c-4dd2-931e-630d90eb98ab.jpg?1783941385"
    }
}
