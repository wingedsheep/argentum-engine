package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lavaclaw Reaches
 * Land
 * This land enters tapped.
 * {T}: Add {B} or {R}.
 * {1}{B}{R}: Until end of turn, this land becomes a 2/2 black and red Elemental creature with
 * "{X}: This creature gets +X/+0 until end of turn." It's still a land.
 *
 * [Effects.BecomeCreature] then [Effects.GrantActivatedAbility] until end of turn — Wandering
 * Fumarole's shape, with an X-cost pump as the granted ability.
 */
val LavaclawReaches = card("Lavaclaw Reaches") {
    typeLine = "Land"
    colorIdentity = "BR"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {B} or {R}.\n" +
        "{1}{B}{R}: Until end of turn, this land becomes a 2/2 black and red Elemental creature with " +
        "\"{X}: This creature gets +X/+0 until end of turn.\" It's still a land."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}{B}{R}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 2,
            toughness = 2,
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.BLACK.name, Color.RED.name),
            duration = Duration.EndOfTurn,
        ) then Effects.GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{X}")
                effect = Effects.ModifyStats(
                    DynamicAmounts.xValue(),
                    DynamicAmounts.fixed(0),
                    EffectTarget.Self,
                    Duration.EndOfTurn,
                )
                description = "{X}: This creature gets +X/+0 until end of turn."
            },
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn,
        )
        description = "{1}{B}{R}: Until end of turn, this land becomes a 2/2 black and red Elemental creature with " +
            "\"{X}: This creature gets +X/+0 until end of turn.\" It's still a land."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Véronique Meignaud"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7066095-f05a-4f2e-ab9c-47c498608ccb.jpg?1783942036"

        ruling("2010-03-01", "A land that becomes a creature may be affected by \"summoning sickness.\" You can't attack with it or use any of its {T} abilities (including its mana abilities) unless it began your most recent turn on the battlefield under your control. Note that summoning sickness cares about when that permanent came under your control, not when it became a creature.")
        ruling("2010-03-01", "When a land becomes a creature, that doesn't count as having a creature enter. The permanent was already on the battlefield; it only changed its types. Abilities that trigger whenever a creature enters won't trigger.")
    }
}
