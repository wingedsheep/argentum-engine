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
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lavaball Trap (Zendikar #135)
 * {6}{R}{R}
 * Instant — Trap
 *
 * If an opponent had two or more lands enter the battlefield under their control this turn, you may
 * pay {3}{R}{R} rather than pay this spell's mana cost.
 * Destroy two target lands. Lavaball Trap deals 4 damage to each creature.
 *
 * The trap condition is judged per opponent — the greatest lands-entered count among them, never a
 * sum across opponents (one land each from two opponents doesn't spring it).
 */
val LavaballTrap = card("Lavaball Trap") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent had two or more lands enter the battlefield under their control this turn, you may pay {3}{R}{R} rather than pay this spell's mana cost.\n" +
        "Destroy two target lands. Lavaball Trap deals 4 damage to each creature."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{3}{R}{R}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.landsEnteredUnderControlThisTurn(Player.You),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            2
        )
    )

    spell {
        targets(TargetFilter.Land, count = 2)
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0))) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature),
                Effects.DealDamage(4, EffectTarget.IterationEntity),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0d411e1-5488-4818-95a4-9f637efb9be6.jpg?1783942143"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "You may target any two lands, not just ones that entered this turn.")
        ruling("2009-10-01", "All creatures are dealt damage, not just ones controlled by the targeted lands' controller(s).")
        ruling("2009-10-01", "If both targeted lands are illegal targets by the time Lavaball Trap resolves, the entire spell doesn't resolve. No creatures are dealt damage.")
    }
}
