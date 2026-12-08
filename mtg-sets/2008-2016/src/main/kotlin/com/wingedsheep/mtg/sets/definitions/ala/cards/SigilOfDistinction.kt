package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sigil of Distinction — Shards of Alara #219
 * {X} · Artifact — Equipment
 *
 * This Equipment enters with X charge counters on it.
 * Equipped creature gets +1/+1 for each charge counter on this Equipment.
 * Equip—Remove a charge counter from this Equipment.
 *
 * The cast-time X reaches the permanent through [EntersWithDynamicCounters] over
 * `DynamicAmounts.xValue()` (Iceberg's shape). The bonus is Banshee's Blade's [GrantDynamicStats]
 * over [GroupFilter.attachedCreature], reading the charge counters off the Equipment itself, so it
 * shrinks the moment a counter is paid away. "Equip—Remove a charge counter" is a non-mana equip
 * cost, hand-rolled with `isEquipAbility = true` like Nightmare Lash; with no charge counters the
 * cost can't be paid, so the ability can't be activated (2008 ruling).
 */
val SigilOfDistinction = card("Sigil of Distinction") {
    manaCost = "{X}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "This Equipment enters with X charge counters on it.\n" +
        "Equipped creature gets +1/+1 for each charge counter on this Equipment.\n" +
        "Equip—Remove a charge counter from this Equipment."

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.CHARGE,
            count = DynamicAmounts.xValue()
        )
    )

    staticAbility {
        val chargeCounters = DynamicAmounts.countersOnSelf(CounterType.CHARGE)
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = chargeCounters,
            toughnessBonus = chargeCounters,
        )
    }

    activatedAbility {
        isEquipAbility = true
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(creature)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "219"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4ac2d98-bc5d-4823-9903-b880988ff0f4.jpg?1783942533"
        ruling(
            "2008-10-01",
            "Removing a charge counter from Sigil of Distinction is the only way to pay for its equip " +
                "ability. If it has no charge counters on it, its equip ability can't be activated."
        )
        ruling(
            "2008-10-01",
            "If Sigil of Distinction is attached to a creature when its equip ability is activated " +
                "targeting a different creature, the first creature will immediately get a little smaller " +
                "because a charge counter has been removed from Sigil of Distinction as a cost. Then, when " +
                "the equip ability resolves, Sigil of Distinction will move to the new creature and the " +
                "first creature will lose the entire bonus the Equipment was giving it."
        )
    }
}
