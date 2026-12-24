package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChaosTerminatorLord = card("Chaos Terminator Lord") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Astartes Warrior"
    power = 3
    toughness = 3
    oracleText = "Lord of Chaos — At the beginning of combat on your turn, another target creature you control " +
        "gains double strike until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74★"
        artist = "Games Workshop"
        flavorText = "\"Charge brothers! Death to the false Emperor!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38b1cb12-cd1c-45f5-a589-cdd4be14e185.jpg?1783920892"
    }
}
