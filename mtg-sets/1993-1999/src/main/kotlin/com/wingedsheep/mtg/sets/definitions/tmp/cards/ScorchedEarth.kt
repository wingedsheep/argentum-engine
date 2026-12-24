package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScorchedEarth = card("Scorched Earth") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X land cards.\n" +
        "Destroy X target lands."

    additionalCost(Costs.additional.DiscardVariableCards(filter = GameObjectFilter.Land))

    spell {
        val lands = targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(lands, Effects.Destroy(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "200"
        artist = "Nicola Leonard"
        flavorText = "\"Fire cleanses as well as destroys; that is the nature of change.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6a97817-d1fd-4ba4-9ced-c2702b081523.jpg?1783946624"
        ruling("2004-10-04", "X can be zero to destroy no lands.")
    }
}
