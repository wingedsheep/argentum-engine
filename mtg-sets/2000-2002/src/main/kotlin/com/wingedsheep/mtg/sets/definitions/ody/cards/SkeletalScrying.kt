package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkeletalScrying = card("Skeletal Scrying") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, exile X cards from your graveyard.\n" +
        "You draw X cards and you lose X life."

    additionalCost(Costs.additional.ExileVariableCards(minCount = 0))

    spell {
        effect = Effects.DrawCards(DynamicAmounts.xValue()) then Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Bob Petillo"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee49bae4-b53f-4d62-9ba6-6105b0087bcf.jpg?1783945239"
    }
}
