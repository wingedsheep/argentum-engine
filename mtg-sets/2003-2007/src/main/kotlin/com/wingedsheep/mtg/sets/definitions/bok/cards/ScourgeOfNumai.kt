package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScourgeOfNumai = card("Scourge of Numai") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon Spirit"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, you lose 2 life if you don't control an Ogre."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            Conditions.Not(Conditions.ControlPermanentOfType(Subtype("Ogre"))),
            Effects.LoseLife(2, EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Arnie Swekel"
        flavorText = "\"Where a once-proud human city stood, only the ruins of Numai remain, deep amid rotting bamboo and plagued by oni.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7692ef1-bfae-411d-a589-f493128ef44b.jpg?1783944195"
    }
}
