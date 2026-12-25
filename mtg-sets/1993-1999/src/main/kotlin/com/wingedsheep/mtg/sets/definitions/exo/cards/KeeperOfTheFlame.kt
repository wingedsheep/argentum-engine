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

val KeeperOfTheFlame = card("Keeper of the Flame") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{R}, {T}: Choose target opponent who has more life than you do as you activate this ability. This " +
        "creature deals 2 damage to that player."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val opponent = target(TargetOpponent(
            restriction = Conditions.CompareAmounts(
                DynamicAmounts.lifeTotal(Player.Candidate),
                ComparisonOperator.GT,
                DynamicAmounts.lifeTotal(Player.You)
            ),
            restrictionOnlyWhenChosen = true
        ))
        effect = Effects.DealDamage(2, opponent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bf246ca-9dfc-400f-8883-acc80ac016e1.jpg?1783946512"
        ruling("2009-10-01", "A different opposing player may be targeted each time the ability is activated.")
        ruling("2009-10-01", "It is only necessary that the condition be true as you activate the ability. The ability will still resolve normally even if the condition is no longer true at that time.")
    }
}
