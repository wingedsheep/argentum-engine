package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val WorthyCause = card("Worthy Cause") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Buyback {2} (You may pay an additional {2} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "You gain life equal to the sacrificed creature's toughness."

    keywordAbility(KeywordAbility.buyback("{2}"))

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        effect = Effects.GainLife(DynamicAmounts.sacrificedToughness())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f610d8b-1782-43a4-bfb3-40887bdedba0.jpg?1783946658"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
