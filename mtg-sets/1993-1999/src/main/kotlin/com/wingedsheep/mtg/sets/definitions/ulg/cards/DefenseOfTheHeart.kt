package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DefenseOfTheHeart = card("Defense of the Heart") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if an opponent controls three or more creatures, sacrifice this " +
        "enchantment, search your library for up to two creature cards, put those cards onto the " +
        "battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Creature, Player.EachOpponent),
            ComparisonOperator.GTE, 3
        )
        effect = Effects.SacrificeTarget(EffectTarget.Self) then
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Creature, count = 2,
                destination = SearchDestination.BATTLEFIELD
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e93381f-627f-41b6-b1b6-45d712a44d8e.jpg?1783946231"
        ruling("2023-09-01", "Defense of the Heart's ability will check if an opponent controls three or more creatures as your upkeep begins. If none of them do, the ability won't trigger at all. If an opponent does, the ability will check again as it tries to resolve. If none of your opponents control three or more creatures at that point, the ability won't do anything. The opponent that controls three or more creatures as the ability resolves doesn't have to be the same opponent that controlled three or more creatures as it triggered.")
        ruling("2023-09-01", "If Defense of the Heart leaves the battlefield while its triggered ability is on the stack, the ability will still resolve as normal.")
    }
}
