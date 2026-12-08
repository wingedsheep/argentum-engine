package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rockslide Elemental
 * {2}{R}
 * Creature — Elemental
 * 1/1
 * First strike
 * Whenever another creature dies, you may put a +1/+1 counter on this creature.
 */
val RockslideElemental = card("Rockslide Elemental") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 1
    toughness = 1
    oracleText = "First strike\n" +
        "Whenever another creature dies, you may put a +1/+1 counter on this creature."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Joshua Hagler"
        flavorText = "On Jund, even the landscape is a deadly hunter. Volcanoes, tar pits, and rock slides seem to prey upon the living."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4f26025-8777-41a2-a871-ea8d1af164ae.jpg?1783942558"
    }
}
