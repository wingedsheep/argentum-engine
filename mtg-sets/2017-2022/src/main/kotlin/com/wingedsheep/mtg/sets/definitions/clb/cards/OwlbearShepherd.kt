package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val OwlbearShepherd = card("Owlbear Shepherd") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Goblin Druid"
    power = 1
    toughness = 4
    oracleText = "At the beginning of your end step, if creatures you control have total power 8 or greater, draw a " +
        "card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).sumPower(), ComparisonOperator.GTE, 8)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "247"
        artist = "Scott Murphy"
        flavorText = "When your pack is nowhere to be found, you form a new one."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a4813b2-3fd7-4a2b-b87a-9ce5bb18bdd4.jpg?1783922706"
        ruling("2022-06-10", "Owlbear Shepherd's ability has an intervening if clause, which means that it checks to see if creatures you control have total power 8 or greater both as it would trigger and as it resolves. If enough creatures have been removed or their total power is reduced to below 8 by the time the ability tries to resolve, you will not draw a card.")
    }
}
