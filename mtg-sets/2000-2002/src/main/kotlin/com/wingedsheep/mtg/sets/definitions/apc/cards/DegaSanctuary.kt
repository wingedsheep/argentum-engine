package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DegaSanctuary = card("Dega Sanctuary") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control a black or red permanent, you gain 2 life. If you " +
        "control a black permanent and a red permanent, you gain 4 life instead."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val first = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLACK))
        val second = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.RED))
        interveningIf = Conditions.Any(first, second)
        effect = Effects.If(Conditions.All(first, second),
            Effects.GainLife(4),
            Effects.GainLife(2)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7ddfdb5-3981-4954-af5f-2459d22ec575.jpg?1783945358"
        ruling("2004-10-04", "You can gain 2 or 4 life, but never 6.")
    }
}
