package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val HeideggerShinraExecutive = card("Heidegger, Shinra Executive") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, target creature you control gets +X/+0 until end of " +
        "turn, where X is the number of Soldiers you control.\n" +
        "At the beginning of your end step, create a number of 1/1 white Soldier creature tokens equal to " +
        "the number of opponents who control more creatures than you."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Soldier")).count(), DynamicAmounts.fixed(0), t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.countPlayersWith(
                Player.EachOpponent,
                Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                    ComparisonOperator.GT,
                    DynamicAmounts.battlefield(Player.ControllerOfSource, GameObjectFilter.Creature).count())
            ),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/c/4/c459f2ec-2aa3-44f6-999f-b1467dd4e27c.jpg?1783906142"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Danciao"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e216baf-0e3c-4173-a852-5c5aeb3a9d79.jpg?1783906367"
        ruling("2025-06-06", "The value of X is calculated only once, as Heidegger's first ability resolves.")
    }
}
