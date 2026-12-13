package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rift Elemental — Future Sight #106 (canonical printing)
 * {R} · Creature — Elemental · 1/1
 *
 * {1}{R}, Remove a time counter from a permanent you control or suspended card you own: This
 * creature gets +2/+0 until end of turn.
 *
 * Taking a suspended card's last time counter triggers its free cast, which resolves before the pump.
 */
val RiftElemental = card("Rift Elemental") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    oracleText = "{1}{R}, Remove a time counter from a permanent you control or suspended card you own: " +
        "This creature gets +2/+0 until end of turn."
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{R}"),
            Costs.RemoveCounters(
                counterType = CounterType.TIME,
                exileFilter = GameObjectFilter.Any.suspended(),
            ),
        )
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Ron Spears"
        flavorText = "\"It's difficult to heal a rift after it begins wandering about on its own.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/670c1a05-0dd2-4535-aa7f-ed33bbe92681.jpg?1783943105"
    }
}
