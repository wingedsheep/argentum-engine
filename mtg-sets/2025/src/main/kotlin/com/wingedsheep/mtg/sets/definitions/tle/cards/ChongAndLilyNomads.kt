package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChongAndLilyNomads = card("Chong and Lily, Nomads") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Bard Ally"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more Bards you control attack, choose one —\n" +
        "• Put a lore counter on each of any number of target Sagas you control.\n" +
        "• Creatures you control get +1/+0 until end of turn for each lore counter among Sagas you control."

    val sagas = GameObjectFilter.Enchantment.withSubtype("Saga")

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Bard"))
        effect = Effects.Modal(listOf(
            mode("Put a lore counter on each of any number of target Sagas you control") {
                targets(TargetFilter(sagas.youControl()), unlimited = true, optional = true)
                effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.LORE, 1, EffectTarget.ContextTarget(0)))
            },
            mode("Give creatures you control +1/+0 for each lore counter among Sagas you control") {
                val lore = DynamicAmounts.battlefield(Player.You, sagas).totalCounters(CounterType.LORE)
                effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl()),
                    Effects.ModifyStats(lore, DynamicAmounts.fixed(0), EffectTarget.IterationEntity))
            }
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Phima"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cf1c3d5-3fae-4a43-81c8-c823d2755b99.jpg?1783904822"
        ruling("2025-10-02", "Putting a lore counter on a Saga outside of the normal timing for lore counters will cause the appropriate chapter ability of that Saga to trigger immediately.")
    }
}
