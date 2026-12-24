package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val EndlessAtlas = card("Endless Atlas") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Draw a card. Activate only if you control three or more lands with the same name."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(
            Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).largestSameNameGroup(), ComparisonOperator.GTE, 3),
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Titus Lunter"
        flavorText = "Guarded by cartographers, disdained by warlords, coveted by adventurers."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2547a42-b2b9-4887-8671-4cf63a7b0eff.jpg?1783934323"
    }
}
