package com.wingedsheep.mtg.sets.definitions.blb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Eluge, the Shoreless Sea
 * {1}{U}{U}{U}
 * Legendary Creature — Elemental Fish
 * *|*
 *
 * Eluge's power and toughness are each equal to the number of Islands you control.
 * Whenever Eluge enters or attacks, put a flood counter on target land. It's an Island
 * in addition to its other types for as long as it has a flood counter on it.
 * The land stays an Island until the counter is gone, even if Eluge leaves the battlefield, so the
 * type change belongs to the resolved trigger and not to a static ability of Eluge.
 * The first instant or sorcery spell you cast each turn costs {U} (or {1}) less to cast for each
 * land you control with a flood counter on it.
 */
val ElugeTheShoreslessSea = card("Eluge, the Shoreless Sea") {
    manaCost = "{1}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Elemental Fish"
    oracleText = "Eluge's power and toughness are each equal to the number of Islands you control.\nWhenever Eluge enters or attacks, put a flood counter on target land. It's an Island in addition to its other types for as long as it has a flood counter on it.\nThe first instant or sorcery spell you cast each turn costs {U} (or {1}) less to cast for each land you control with a flood counter on it."

    // */\* = number of Islands you control
    dynamicStats(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Island")).count()
    )

    // Whenever Eluge enters the battlefield, put a flood counter on target land
    triggeredAbility {
        trigger = Triggers.self.enters()
        val land = target(TargetFilter.Land)
        effect = Effects.AddCounters(CounterType.FLOOD, 1, land) then
            Effects.AddSubtype("Island", land, Duration.WhileAffectedHasCounter(CounterType.FLOOD))
        description = "Put a flood counter on target land. It's an Island in addition to its other types " +
            "for as long as it has a flood counter on it."
    }

    // Whenever Eluge attacks, put a flood counter on target land
    triggeredAbility {
        trigger = Triggers.self.attacks()
        val land = target(TargetFilter.Land)
        effect = Effects.AddCounters(CounterType.FLOOD, 1, land) then
            Effects.AddSubtype("Island", land, Duration.WhileAffectedHasCounter(CounterType.FLOOD))
        description = "Put a flood counter on target land. It's an Island in addition to its other types " +
            "for as long as it has a flood counter on it."
    }

    // First instant/sorcery each turn costs {U} less per flood-counter land you control
    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.InstantOrSorcery),
            modification = CostModification.ReduceColoredPerUnit(
                symbols = "{U}",
                countSource = CostReductionSource.PermanentsWithCounterYouControl(
                    filter = GameObjectFilter.Land,
                    counterType = CounterType.FLOOD,
                ),
            ),
            gating = CostGating.NthOfTypePerTurn(1),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "49"
        artist = "Chase Stone"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f2bf6ba-cd1a-4382-9572-6dfbcf6ed0c6.jpg?1721426077"
    }
}
