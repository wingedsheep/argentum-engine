package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val FlyingDrone = card("Flying Drone") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Robot Scout"
    power = 1
    toughness = 2
    oracleText = "Flying, vigilance\n" +
        "{1}{U}, {T}: Draw a card, then discard a card. This ability costs {1}{U} less to activate if " +
        "another creature with flying entered the battlefield under your control this turn."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap)
        effect = Effects.DrawCards(1) then Effects.Discard(1)
        costsLessIf("{1}{U}", Conditions.CompareAmounts(
            DynamicAmounts.permanentsEnteredUnderControlThisTurn(
                GameObjectFilter.Creature.withKeyword(Keyword.FLYING).notSourceItself()
            ),
            ComparisonOperator.GT, 0
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "621"
        artist = "Anthony Devine"
        flavorText = "\"It's no Redwing, but it'll do.\"\n—Captain America, Sam Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fea3eb2-9360-41fc-890e-8377e69fb9e3.jpg?1783903074"
    }
}
