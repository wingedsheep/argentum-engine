package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFantasticar = card("The Fantasticar") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Vehicle"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever you cast a noncreature spell, you may have The Fantasticar become an artifact creature " +
        "until end of turn.\n" +
        "Whenever you cast your fourth noncreature spell each turn, you may sacrifice The Fantasticar. If " +
        "you do, create four 4/4 colorless Construct artifact creature tokens with flying and haste."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.May(Effects.AddCardType("Creature", EffectTarget.Self, Duration.EndOfTurn))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.spellsCastThisTurn(filter = GameObjectFilter.Noncreature), ComparisonOperator.EQ, 4)
        effect = Effects.May(Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.CreateToken(
                power = 4, toughness = 4, count = 4,
                creatureTypes = setOf("Construct"),
                keywords = setOf(Keyword.FLYING, Keyword.HASTE),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/0/9/0910f9ee-755f-4a94-a2ab-20df2d7f7f27.jpg?1783902806"
            )
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Maxim Ruabtsev"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed0beb69-8441-4104-9990-81bd82f81f9a.jpg?1786399169"
    }
}
