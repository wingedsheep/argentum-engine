package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoxPoison = card("Mox Poison") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color. You get two poison counters."

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        timing = TimingRule.ManaAbility
        effect = Effects.AddAnyColorMana() then
            Effects.AddCounters(CounterType.POISON, 2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20230251"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22c26e44-e129-4c4d-b552-3cc8774ce1a4.jpg?1783917757"
        ruling("2024-11-08", "Playtest cards aren’t legal for play in any tournament format other than Mystery Booster Limited formats. On the other hand, we expect they will spice up a wide variety of non-tournament games (as long as everyone’s on the same page about using them!).")
        ruling("2024-11-08", "For many playtest cards, you’ll need to make a generous assumption that basic game rules would be updated to allow them to work. The Mystery Booster 2 Playtest Card Notes section (reproduced here in individual Gatherer rulings) provides guidance for fitting these cards into the existing rules structure.")
        ruling("2024-11-08", "Playtest cards use a modified version of game symbols, such as {T} and {W}. These modified symbols should be treated as the standard symbols during play.")
    }
}
