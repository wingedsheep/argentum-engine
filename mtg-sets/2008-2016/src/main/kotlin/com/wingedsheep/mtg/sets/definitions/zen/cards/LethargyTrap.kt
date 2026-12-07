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
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lethargy Trap (Zendikar #51)
 * {3}{U}
 * Instant — Trap
 *
 * If three or more creatures are attacking, you may pay {U} rather than pay this spell's mana cost.
 * Attacking creatures get -3/-0 until end of turn.
 *
 * The trap condition counts every attacking creature on the battlefield, whoever controls it.
 * The -3/-0 applies to every attacking creature (any controller) at resolution.
 */
val LethargyTrap = card("Lethargy Trap") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Trap"
    oracleText = "If three or more creatures are attacking, you may pay {U} rather than pay this spell's mana cost.\n" +
        "Attacking creatures get -3/-0 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{U}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            ComparisonOperator.GTE,
            3
        )
    )

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking()),
            Effects.ModifyStats(-3, 0, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Anthony Francisco"
        flavorText = "Suddenly, Zurdi didn't care about treasure, glory, food . . . or the drakes circling above."
        imageUri = "https://cards.scryfall.io/normal/front/3/5/351aa3f2-864a-4921-a01c-8712560087bb.jpg"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
    }
}
