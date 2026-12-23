package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SurgeOfStrength = card("Surge of Strength") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard a red or green card.\n" +
        "Target creature gains trample and gets +X/+0 until end of turn, where X is that creature's mana " +
        "value."

    additionalCost(Costs.additional.DiscardCards(filter = GameObjectFilter.Any.withAnyColor(Color.RED, Color.GREEN)))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature) then
            Effects.ModifyStats(DynamicAmounts.manaValueOf(creature), DynamicAmounts.fixed(0), creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Ruth Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96fff700-af02-4861-b7ed-be9950e69bf1.jpg?1783947166"
    }
}
