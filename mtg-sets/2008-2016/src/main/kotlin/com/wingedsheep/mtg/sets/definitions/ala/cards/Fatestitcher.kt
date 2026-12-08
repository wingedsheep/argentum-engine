package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fatestitcher
 * {3}{U}
 * Creature — Zombie Wizard
 * 1/2
 * {T}: You may tap or untap another target permanent.
 * Unearth {U}
 *
 * The tap-or-untap is Tideforce Elemental's optional modal shape (the choice is made on
 * resolution), aimed at any other permanent. Unearth hands it haste, so an unearthed
 * Fatestitcher can tap a blocker or untap a land the turn it returns.
 */
val Fatestitcher = card("Fatestitcher") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Zombie Wizard"
    power = 1
    toughness = 2
    oracleText = "{T}: You may tap or untap another target permanent.\n" +
        "Unearth {U} ({U}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter.Permanent.other())
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent), "Tap target"),
                    Mode.noTarget(Effects.Untap(permanent), "Untap target")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
    }

    unearth("{U}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "E. M. Gist"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e4becff-8280-4e29-a370-bf82fb6734d5.jpg?1783942575"
    }
}
