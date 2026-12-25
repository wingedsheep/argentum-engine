package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val KeeperOfTheBeasts = card("Keeper of the Beasts") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{G}, {T}: Choose target opponent who controls more creatures than you do as you activate this " +
        "ability. Create a 2/2 green Beast creature token."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        target(TargetOpponent(
            restriction = Conditions.CompareAmounts(
                DynamicAmounts.count(Player.Candidate, Zone.BATTLEFIELD, GameObjectFilter.Creature),
                ComparisonOperator.GT,
                DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Creature)
            ),
            restrictionOnlyWhenChosen = true
        ))
        effect = Effects.CreateToken(2, 2, setOf(Color.GREEN), setOf("Beast"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cccccf78-8b00-406b-a2b7-0e6ba76703d0.jpg?1783946506"
        ruling("2009-10-01", "A different opposing player may be targeted each time the ability is activated.")
        ruling("2009-10-01", "It is only necessary that the condition be true as you activate the ability. The ability will still resolve normally even if the condition is no longer true at that time.")
    }
}
