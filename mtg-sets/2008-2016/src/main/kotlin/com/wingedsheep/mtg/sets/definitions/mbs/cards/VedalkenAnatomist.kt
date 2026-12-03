package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vedalken Anatomist
 * {2}{U}
 * Creature — Phyrexian Vedalken Wizard
 * 1/2
 * {2}{U}, {T}: Put a -1/-1 counter on target creature. You may tap or untap that creature.
 *
 * The tap-or-untap choice is made on resolution, after the counter lands — the [Pestermite]
 * idiom, an [Effects.May] over a two-[Mode] modal with `countsAsModalSpell = false`. A creature
 * the counter brings to 0 toughness is still on the battlefield until state-based actions are
 * checked, so the optional tap/untap is harmless there. If the target is illegal on resolution,
 * the ability doesn't resolve and neither half happens.
 */
val VedalkenAnatomist = card("Vedalken Anatomist") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Vedalken Wizard"
    power = 1
    toughness = 2
    oracleText = "{2}{U}, {T}: Put a -1/-1 counter on target creature. You may tap or untap that creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t) then
            Effects.May(
                Effects.Modal(
                    modes = listOf(
                        Mode.noTarget(Effects.Tap(t), "Tap that creature"),
                        Mode.noTarget(Effects.Untap(t), "Untap that creature")
                    ),
                    chooseCount = 1,
                    countsAsModalSpell = false
                )
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Greg Staples"
        flavorText = "\"Specimen 211 examination report. Observation: graft sublimation incomplete. " +
            "Result: death. Prepare specimen 212.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c13bb9b-c4e9-4b82-852a-dbd5602b1aa9.jpg?1783941385"
    }
}
