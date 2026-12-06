package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Arrow Volley Trap (Zendikar #2)
 * {3}{W}{W}
 * Instant — Trap
 *
 * If four or more creatures are attacking, you may pay {1}{W} rather than pay this spell's mana cost.
 * Arrow Volley Trap deals 5 damage divided as you choose among any number of target attacking creatures.
 *
 * The trap condition counts every attacking creature on the battlefield, whoever controls it.
 */
val ArrowVolleyTrap = card("Arrow Volley Trap") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Trap"
    oracleText = "If four or more creatures are attacking, you may pay {1}{W} rather than pay this spell's mana cost.\n" +
        "Arrow Volley Trap deals 5 damage divided as you choose among any number of target attacking creatures."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{1}{W}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            ComparisonOperator.GTE,
            4
        )
    )

    spell {
        targets(
            TargetFilter.AttackingCreature,
            unlimited = true,
            dynamicMaxCount = DynamicAmounts.fixed(5),
        )
        effect = Effects.DividedDamage(total = 5, minTargets = 1, maxTargets = 5)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d94d5ae2-4d37-4c5f-b490-e578297d87c2.jpg?1783942176"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "You divide the damage as you cast Arrow Volley Trap, not as it resolves. Each target must be assigned at least 1 damage.")
    }
}
