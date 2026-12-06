package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Refraction Trap (Worldwake #17)
 * {3}{W}
 * Instant — Trap
 *
 * If an opponent cast a red instant or sorcery spell this turn, you may pay {W} rather than pay
 * this spell's mana cost.
 * Prevent the next 3 damage that a source of your choice would deal to you and/or permanents you
 * control this turn. If damage is prevented this way, Refraction Trap deals that much damage to any
 * target.
 *
 * Divine Deflection's shared 3-point pool, keyed to a source chosen on resolution. The only target
 * is the damage recipient, chosen on cast; the reaction is part of the prevention (no stack). The
 * trap condition is per opponent, like Mindbreak Trap's.
 */
val RefractionTrap = card("Refraction Trap") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent cast a red instant or sorcery spell this turn, you may pay {W} rather than " +
        "pay this spell's mana cost.\n" +
        "Prevent the next 3 damage that a source of your choice would deal to you and/or permanents you " +
        "control this turn. If damage is prevented this way, Refraction Trap deals that much damage to any target."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{W}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.spellsCastThisTurn(
                    Player.You,
                    GameObjectFilter.InstantOrSorcery.withColor(Color.RED)
                ),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            1
        )
    )

    spell {
        val victim = target(Targets.Any)
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            amount = DynamicAmounts.fixed(3),
            toGroup = GameObjectFilter.Permanent.youControl(),
            alsoToYou = true,
            onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), victim),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcdceb36-fd36-4315-8ebe-9b8fc3777428.jpg?1783942065"
        ruling("2010-03-01", "Refraction Trap's only target is the permanent or player it may deal damage to. You choose that target as you cast Refraction Trap, not at the time it prevents damage.")
        ruling("2010-03-01", "Refraction Trap doesn't target the source of the damage it prevents. You choose that source as Refraction Trap resolves. If you cast Refraction Trap for {W}, the source you choose doesn't have to be the red instant or sorcery spell an opponent cast.")
        ruling("2010-03-01", "If the chosen source would simultaneously deal damage to multiple permanents you control, or would simultaneously deal damage to you and at least one permanent you control, you choose which of that damage to prevent.")
        ruling("2010-03-01", "If Refraction Trap can't deal damage to the targeted permanent or player (because the creature is no longer on the battlefield, for example), it will still prevent damage. It just won't deal any damage itself.")
    }
}
