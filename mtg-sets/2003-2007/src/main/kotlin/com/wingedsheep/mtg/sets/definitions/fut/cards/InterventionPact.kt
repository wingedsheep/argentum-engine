package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Intervention Pact — Future Sight #8 (only printing, 2007)
 * {0} · Instant · white color indicator
 *
 * The next time a source of your choice would deal damage to you this turn, prevent that damage.
 * You gain life equal to the damage prevented this way.
 * At the beginning of your next upkeep, pay {1}{W}{W}. If you don't, you lose the game.
 *
 * Reverse Damage's shield (the source is chosen on resolution, the shield spends itself on that
 * source's next instance of damage to you, and the life gain reads the amount actually prevented)
 * followed by Pact of Negation's delayed upkeep trigger. The trigger is scheduled by the spell's own
 * resolution whether or not a source was available to choose, so it fires regardless of whether any
 * damage is ever prevented (2007 ruling).
 */
val InterventionPact = card("Intervention Pact") {
    manaCost = "{0}"
    colorIdentity = "W"
    colorIndicator = "W"
    typeLine = "Instant"
    oracleText = "The next time a source of your choice would deal damage to you this turn, prevent that " +
        "damage. You gain life equal to the damage prevented this way.\n" +
        "At the beginning of your next upkeep, pay {1}{W}{W}. If you don't, you lose the game."

    spell {
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            onPrevented = Effects.GainLife(DynamicAmounts.preventedDamage())
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            effect = Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{1}{W}{W}"),
                suffer = Effects.LoseGame(),
                consequenceDescription = "lose the game",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bca127ef-349e-4380-875d-49c14fa03b18.jpg?1783943128"
        ruling(
            "2013-06-07",
            "Although originally printed with a characteristic-defining ability that defined its color, this " +
                "card now has a color indicator. This color indicator can't be affected by text-changing effects " +
                "(such as the one created by Crystal Spray), although color-changing effects can still overwrite it."
        )
        ruling(
            "2007-05-01",
            "The delayed triggered ability will trigger regardless of whether any damage is actually prevented."
        )
    }
}
