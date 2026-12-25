package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val KeeperOfTheDead = card("Keeper of the Dead") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{B}, {T}: Choose target opponent who has at least two fewer creature cards in their graveyard " +
        "than you do as you activate this ability. Destroy target nonblack creature that player controls."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val opponent = target(TargetOpponent(
            restriction = Conditions.CompareAmounts(
                DynamicAmounts.count(Player.Candidate, Zone.GRAVEYARD, GameObjectFilter.Creature) + 2,
                ComparisonOperator.LTE,
                DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature)
            ),
            restrictionOnlyWhenChosen = true
        ))
        val victim = target(TargetFilter.Creature.notColor(Color.BLACK).targetPlayerControls(opponent))
        effect = Effects.Destroy(victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b641171-35bc-4945-ada9-3ea28ea9fabf.jpg?1783946516"
        ruling("2009-10-01", "A different opposing player may be targeted each time the ability is activated.")
        ruling("2009-10-01", "It is only necessary that the condition be true as you activate the ability. The ability will still resolve normally even if the condition is no longer true at that time.")
    }
}
