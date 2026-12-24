package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AscendantAcolyte = card("Ascendant Acolyte") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Monk"
    power = 1
    toughness = 1
    oracleText = "This creature enters with a +1/+1 counter on it for each +1/+1 counter among other creatures you " +
        "control.\n" +
        "At the beginning of your upkeep, double the number of +1/+1 counters on this creature."

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature, excludeSelf = true)
                .totalCounters(CounterType.PLUS_ONE_PLUS_ONE)
        )
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DoubleCounters(target = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Micah Epstein"
        flavorText = "\"Limits exist solely to test the will.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/1/918a9e38-29ec-4279-8cf6-f01141497cab.jpg?1783923989"
        ruling("2022-02-18", "If Ascendant Acolyte is entering the battlefield at the same time as other creatures, it doesn't count any counters those other creatures would enter the battlefield with.")
    }
}
