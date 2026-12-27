package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion

val TheWilds = card("The Wilds") {
    colorIdentity = ""
    typeLine = "Plane — Eldraine"
    oracleText = "When you planeswalk to The Wilds and at the beginning of your upkeep, create a Food token.\nWhenever chaos ensues, target player sacrifices a creature of their choice. If they do, you create a Food token. You create two Food tokens instead if the sacrificed creature's toughness was 4 or greater."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.CreatePredefinedToken("Food", imageUri = "https://cards.scryfall.io/normal/front/9/5/95a625ba-330c-4677-a9b3-9c471225b204.jpg?1783916643")
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreatePredefinedToken("Food", imageUri = "https://cards.scryfall.io/normal/front/9/5/95a625ba-330c-4677-a9b3-9c471225b204.jpg?1783916643")
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val player = target(Targets.Player)
        effect = Effects.IfYouDo(
            action = Effects.Sacrifice(GameObjectFilter.Creature, target = player),
            then = Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.sacrificedToughness(), ComparisonOperator.GTE, 4),
                Effects.CreatePredefinedToken("Food", count = 2, imageUri = "https://cards.scryfall.io/normal/front/9/5/95a625ba-330c-4677-a9b3-9c471225b204.jpg?1783916643"),
                Effects.CreatePredefinedToken("Food", imageUri = "https://cards.scryfall.io/normal/front/9/5/95a625ba-330c-4677-a9b3-9c471225b204.jpg?1783916643")
            ),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Chris Seaman"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fccd76c-cce9-4ae3-84c1-000e54ca4734.jpg?1783917261"
    }
}
