package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tideforce Elemental
 * {2}{U}
 * Creature — Elemental
 * 2/1
 * {U}, {T}: You may tap or untap another target creature.
 * Landfall — Whenever a land you control enters, you may untap this creature.
 *
 * Canonical printing lives in Worldwake (the earliest real printing). The tap-or-untap is
 * Stonybrook Angler's optional modal shape, choosing on resolution, aimed at another creature;
 * landfall untaps it so it can activate again the same turn.
 */
val TideforceElemental = card("Tideforce Elemental") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 1
    oracleText = "{U}, {T}: You may tap or untap another target creature.\n" +
        "Landfall — Whenever a land you control enters, you may untap this creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val creature = target(TargetFilter.OtherCreature)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(creature), "Tap target"),
                    Mode.noTarget(Effects.Untap(creature), "Untap target")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Donato Giancola"
        flavorText = "Ebb and flow, high tide and low, quick as sand and just as slow."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f23e758d-c9a4-4f8e-b366-634f8c451b61.jpg"
    }
}
