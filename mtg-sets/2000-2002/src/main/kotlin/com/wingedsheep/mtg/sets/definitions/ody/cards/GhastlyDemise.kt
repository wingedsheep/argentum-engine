package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GhastlyDemise = card("Ghastly Demise") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature if its toughness is less than or equal to the number of cards in " +
        "your graveyard."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.notColor(Color.BLACK)))
        effect = Effects.If(
            condition = Conditions.CompareAmounts(DynamicAmounts.toughnessOf(t), ComparisonOperator.LTE, DynamicAmounts.cardsInYourGraveyard()),
            then = Effects.Destroy(t),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Gary Ruddell"
        flavorText = "\"Anyone can snap her fingers and yank a soul. I prefer to kill creatively.\"\n—Braids, dementia summoner"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9d2bfa3-0499-43ea-a76d-b12fddbc104e.jpg?1783945245"
        ruling("2020-11-10", "Because Ghastly Demise isn't put into your graveyard until it's finished resolving, it won't be counted when determining whether the creature is destroyed.")
        ruling("2020-11-10", "Ghastly Demise can target any nonblack creature. Compare the creature's toughness to the number of cards in your graveyard as Ghastly Demise resolves to see if that creature is destroyed.")
    }
}
