package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MadDog = card("Mad Dog") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your end step, if this creature didn't attack or come under your control this " +
        "turn, sacrifice it."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.All(
            Conditions.Not(Conditions.SourceAttackedThisTurn),
            Conditions.SourceMatches(GameObjectFilter.Permanent.controlledSinceTurnBegan())
        )
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "202"
        artist = "Ron Spencer"
        flavorText = "The bones it buries may be yours."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7be2da24-a0cd-4e90-bc29-4da649fa56bf.jpg?1783945227"
    }
}
