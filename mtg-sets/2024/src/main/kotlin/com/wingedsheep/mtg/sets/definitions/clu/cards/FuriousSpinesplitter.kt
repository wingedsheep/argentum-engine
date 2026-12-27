package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FuriousSpinesplitter = card("Furious Spinesplitter") {
    manaCost = "{2}{R/G}{R/G}"
    colorIdentity = "GR"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "At the beginning of your end step, put a +1/+1 counter on this creature for each opponent who was dealt damage this turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val opponents = DynamicAmounts.countPlayersWith(
            Player.EachOpponent,
            Conditions.CompareAmounts(DynamicAmounts.damageReceivedThisTurn(Player.Candidate), ComparisonOperator.GT, 0)
        )
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, opponents, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Elizabeth Peiró"
        flavorText = "The Gruul believe the best way to protect Ravnica's wilderness is to destroy civilization and all who defend it."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/205a6ed6-38b0-42cd-a564-65ce19fb9031.jpg?1783912576"
        ruling("2024-02-02", "Furious Spinesplitter doesn't need to have been on the battlefield when the damage was dealt.")
    }
}
