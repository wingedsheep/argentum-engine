package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val GuinanAncientAdvisor = card("Guinan, Ancient Advisor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — El-Aurian Advisor"
    power = 1
    toughness = 4
    oracleText = "{1}, {T}: Put a +1/+1 counter on each creature you control that entered this turn. If you put two " +
        "or more +1/+1 counters on creatures this way, draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.Pipeline {
            val before = storeNumber(DynamicAmounts.plusOneCountersPutOnYourCreaturesThisTurn())
            val entered = gather(GameObjectFilter.Creature.youControl().enteredThisTurn())
            run(Effects.AddCountersToCollection(entered, CounterType.PLUS_ONE_PLUS_ONE))
            ifThen(Conditions.CompareAmounts(
                DynamicAmounts.plusOneCountersPutOnYourCreaturesThisTurn(), ComparisonOperator.GTE, before.amount + 2
            )) {
                run(Effects.DrawCards(1))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Nicky Barkla"
        flavorText = "\"Human intuition and instinct are not always right, but they do make life interesting.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06fa6050-0f9d-46a2-9635-8d05899dbc49.jpg?1792507961"
    }
}
