package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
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
 * Ricochet Trap (Worldwake #87)
 * {3}{R}
 * Instant — Trap
 *
 * If an opponent cast a blue spell this turn, you may pay {R} rather than pay this spell's mana cost.
 * Change the target of target spell with a single target.
 *
 * The trap condition is Refraction Trap's per-opponent cast count; the spell is Misdirection's
 * shape — "with a single target" is the `withSingleTarget()` targeting restriction, and
 * [Effects.ChangeTarget] asks for the new target on resolution (unchanged if there's none).
 */
val RicochetTrap = card("Ricochet Trap") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent cast a blue spell this turn, you may pay {R} rather than pay this spell's mana cost.\n" +
        "Change the target of target spell with a single target."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{R}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.spellsCastThisTurn(
                    Player.You,
                    GameObjectFilter.Any.withColor(Color.BLUE)
                ),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            1
        )
    )

    spell {
        target(TargetFilter.SpellOnStack.withSingleTarget())
        effect = Effects.ChangeTarget()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d782375-9192-4ed0-bd79-f3404e5a1b01.jpg?1783942048"
        ruling("2010-03-01", "If you cast Ricochet Trap for {R}, you don't have to target the blue spell an opponent cast.")
        ruling("2010-03-01", "Ricochet Trap targets only the spell whose target will be changed. It doesn't directly affect the original target of that spell or the new target of that spell.")
        ruling("2010-03-01", "You don't choose the new target for the spell until Ricochet Trap resolves. You must change the target if possible. However, you can't change the target to an illegal target. If there are no legal targets to choose from, the target isn't changed. It doesn't matter if the original target of that spell has somehow become illegal itself.")
        ruling("2010-03-01", "If you cast Ricochet Trap targeting a spell that targets a spell on the stack (like Cancel does, for example), you can't change that spell's target to itself. You can, however, change that spell's target to Ricochet Trap. If you do, that spell won't resolve when it tries to resolve because Ricochet Trap will have left the stack by then.")
        ruling("2010-03-01", "If a spell targets multiple things, you can't target it with Ricochet Trap, even if all but one of those targets have become illegal.")
        ruling("2010-03-01", "If a spell targets the same player or object multiple times, you can't target it with Ricochet Trap.")
    }
}
