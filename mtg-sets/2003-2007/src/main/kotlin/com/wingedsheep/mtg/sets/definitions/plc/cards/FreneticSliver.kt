package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Frenetic Sliver
 * {1}{U}{R}
 * Creature — Sliver
 * 2/2
 * All Slivers have "{0}: If this permanent is on the battlefield, flip a coin. If you win the flip,
 * exile this permanent and return it to the battlefield under its owner's control at the beginning
 * of the next end step. If you lose the flip, sacrifice it."
 *
 * The zone test is what stops a Sliver activated many times in response to itself from flipping
 * more than one coin: after the first flip it is gone, and a Sliver that has already come back is a
 * new object, so [Conditions.SourceInZone] answers no for the older activations.
 */
val FreneticSliver = card("Frenetic Sliver") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers have \"{0}: If this permanent is on the battlefield, flip a coin. " +
        "If you win the flip, exile this permanent and return it to the battlefield under its " +
        "owner's control at the beginning of the next end step. If you lose the flip, sacrifice it.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Mana("{0}"),
                effect = Effects.If(
                    Conditions.SourceInZone(Zone.BATTLEFIELD),
                    Effects.FlipCoin(
                        wonEffect = Patterns.Exile.exileUntilEndStep(EffectTarget.Self),
                        lostEffect = Effects.SacrificeTarget(EffectTarget.Self)
                    )
                ),
                descriptionOverride = "{0}: If this permanent is on the battlefield, flip a coin. If you win the " +
                    "flip, exile this permanent and return it to the battlefield under its owner's control at " +
                    "the beginning of the next end step. If you lose the flip, sacrifice it."
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/424b1d87-ff9d-4511-a196-b8ae8b5b5e1d.jpg?1783943134"
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn’t provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it’s no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
        ruling("2007-02-01", "For any given Sliver, this ability can be activated numerous times in response to itself, but the end result is that only one coin will be flipped for that Sliver.")
    }
}
