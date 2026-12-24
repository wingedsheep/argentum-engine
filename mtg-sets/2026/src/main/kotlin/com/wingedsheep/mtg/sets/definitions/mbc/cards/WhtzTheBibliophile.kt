package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WhtzTheBibliophile = card("Whtz, the Bibliophile") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Homunculus"
    power = 1
    toughness = 3
    oracleText = "Rulebreaker — A deck with this commander has no maximum deck size.\n" +
        "{3}, {T}: You draw a card and gain 1 life. This ability costs {3} less to activate if you had 200 " +
        "or more cards in your starting deck."

    commanderDeckRule = CommanderDeckRule(noMaximumSize = true)

    staticAbility {
        ability = ReduceActivatedAbilityCost(filter = GroupFilter.source(), amount = DynamicAmounts.fixed(3))
        condition = Conditions.CompareAmounts(DynamicAmounts.startingDeckSize(), ComparisonOperator.GTE, 200)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.DrawCards(1) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Leanna Crossan"
        flavorText = "Created to keep the library well-stocked."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/726f8ac7-d7a3-442c-adb6-82836e4490a7.jpg?1792741827"
    }
}
