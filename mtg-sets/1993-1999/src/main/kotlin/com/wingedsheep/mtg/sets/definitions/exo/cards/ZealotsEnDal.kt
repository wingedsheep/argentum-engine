package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ZealotsEnDal = card("Zealots en-Dal") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, if all nonland permanents you control are white, you gain 1 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.Not(Conditions.YouControl(
            GameObjectFilter.NonlandPermanent.notColor(Color.WHITE)
        ))
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Brom"
        flavorText = "\"Great chains shall free our warriors.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a9fb486-1d6a-478e-af6e-fd8539dc646d.jpg?1783946526"
    }
}
