package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BogardanPhoenix = card("Bogardan Phoenix") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature dies, exile it if it had a death counter on it. Otherwise, return it to the " +
        "battlefield under your control and put a death counter on it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.lastKnownSourceCounters(CounterType.DEATH), ComparisonOperator.GT, 0
            ),
            then = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD),
            otherwise = Effects.Move(
                EffectTarget.Self, Zone.BATTLEFIELD,
                fromZone = Zone.GRAVEYARD,
                controllerOverride = EffectTarget.Controller
            ) then Effects.AddCounters(CounterType.DEATH, 1, EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "David O'Connor"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/253db28a-3873-4364-80d7-a8164000ea9e.jpg?1783946990"
        ruling("2006-02-01", "Errata streamlined the trigger and got rid of the replacement effect. In both cases, it will go to the graveyard. In one it will then come back onto the battlefield; in the other it will then be exiled.")
    }
}
