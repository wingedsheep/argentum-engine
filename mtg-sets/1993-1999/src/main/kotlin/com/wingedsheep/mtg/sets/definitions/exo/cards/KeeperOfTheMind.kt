package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val KeeperOfTheMind = card("Keeper of the Mind") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{U}, {T}: Choose target opponent who has at least two more cards in hand than you do as you " +
        "activate this ability. Draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        target(TargetOpponent(
            restriction = Conditions.CompareAmounts(
                DynamicAmounts.count(Player.Candidate, Zone.HAND),
                ComparisonOperator.GTE,
                DynamicAmounts.count(Player.You, Zone.HAND) + 2
            ),
            restrictionOnlyWhenChosen = true
        ))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bc232d4-ab4f-4d88-a9ec-72403d05ec04.jpg?1783946524"
        ruling("2009-10-01", "A different opposing player may be targeted each time the ability is activated.")
        ruling("2009-10-01", "It is only necessary that the condition be true as you activate the ability. The ability will still resolve normally even if the condition is no longer true at that time.")
    }
}
