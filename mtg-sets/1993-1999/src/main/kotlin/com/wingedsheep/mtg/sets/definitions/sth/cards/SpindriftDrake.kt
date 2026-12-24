package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpindriftDrake = card("Spindrift Drake") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you pay {U}."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Mana("{U}"), Effects.SacrificeTarget(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Anthony S. Waters"
        flavorText = "Sea brine for blood, washing foam for laughter."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c881c388-430f-4a4b-9cd1-fba0a2bc2cd6.jpg?1783946567"
    }
}
