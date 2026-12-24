package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FleshCarver = card("Flesh Carver") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Intimidate (This creature can't be blocked except by artifact creatures and/or creatures that " +
        "share a color with it.)\n" +
        "{1}{B}, Sacrifice another creature: Put two +1/+1 counters on this creature.\n" +
        "When this creature dies, create an X/X black Horror creature token, where X is this creature's " +
        "power."

    keywords(Keyword.INTIMIDATE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
        description = "{1}{B}, Sacrifice another creature: Put two +1/+1 counters on this creature."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateDynamicToken(
            dynamicPower = DynamicAmounts.triggeringPower(),
            dynamicToughness = DynamicAmounts.triggeringPower(),
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Horror"),
            imageUri = "https://cards.scryfall.io/normal/front/f/a/fadae5ee-1973-4905-8b37-69e826523905.jpg?1783938797",
        )
        description = "When this creature dies, create an X/X black Horror creature token, where X is this creature's power."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Jesper Ejsing"
        flavorText = "\"Just a taste?\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf0f88d9-681c-4152-bb45-628850717430.jpg?1783938870"
        ruling("2014-11-07", "Use Flesh Carver’s power when it died (including any +1/+1 counters it had) to determine the value of X.")
    }
}
