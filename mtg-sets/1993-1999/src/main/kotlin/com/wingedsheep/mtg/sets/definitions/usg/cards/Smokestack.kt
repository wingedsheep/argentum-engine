package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Smokestack = card("Smokestack") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, you may put a soot counter on this artifact.\n" +
        "At the beginning of each player's upkeep, that player sacrifices a permanent of their choice for " +
        "each soot counter on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.SOOT, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            DynamicAmounts.countersOn(EffectTarget.Self, CounterType.SOOT),
            EffectTarget.PlayerRef(Player.ActivePlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "309"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a37ab2d-094f-431e-878f-93aef0360413.jpg?1783946302"
        ruling("2004-10-04", "If a player does not have enough permanents, they sacrifice all the ones they have.")
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
