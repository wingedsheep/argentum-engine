package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val KeeperOfTheLight = card("Keeper of the Light") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{W}, {T}: Choose target opponent who has more life than you do as you activate this ability. You " +
        "gain 3 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        target(TargetOpponent(
            restriction = Conditions.CompareAmounts(
                DynamicAmounts.lifeTotal(Player.Candidate),
                ComparisonOperator.GT,
                DynamicAmounts.lifeTotal(Player.You)
            ),
            restrictionOnlyWhenChosen = true
        ))
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06eda847-c599-4163-b48b-aa76b153ed86.jpg?1783946531"
        ruling("2009-10-01", "A different opposing player may be targeted each time the ability is activated.")
        ruling("2009-10-01", "It is only necessary that the condition be true as you activate the ability. The ability will still resolve normally even if the condition is no longer true at that time.")
    }
}
