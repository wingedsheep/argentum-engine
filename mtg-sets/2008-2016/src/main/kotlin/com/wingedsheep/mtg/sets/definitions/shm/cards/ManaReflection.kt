package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap

/**
 * Mana Reflection — Shadowmoor #122
 * {4}{G}{G} · Enchantment
 *
 * If you tap a permanent for mana, it produces twice as much of that mana instead.
 *
 * Canonical printing: Shadowmoor, the card's first printing.
 *
 * Nyxbloom Ancient's [MultiplyManaOnSourceTap] at multiplier 2. The filter is read from Mana
 * Reflection's controller, so `.youControl()` is the printed "If you tap". The primitive only
 * scales mana abilities with {T} in their cost, leaves separate "whenever you tap" triggered mana
 * abilities alone, and stacks multiplicatively — exactly the rulings below.
 */
val ManaReflection = card("Mana Reflection") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "If you tap a permanent for mana, it produces twice as much of that mana instead."

    staticAbility {
        ability = MultiplyManaOnSourceTap(
            sourceFilter = GameObjectFilter.Permanent.youControl(),
            multiplier = 2
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Terese Nielsen & Ron Spencer"
        flavorText = "Despite its darkness, Shadowmoor doesn't want for growth. Legions of creeping things thrive in the shade."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fcf02eb-2aaa-4c22-a3b3-f57019664118.jpg?1783942742"
        ruling("2020-08-07", "You're \"tapping a permanent for mana\" only if you're activating a mana ability of that permanent that includes the {T} symbol in its cost. A mana ability produces mana as part of its effect.")
        ruling("2020-08-07", "If an ability triggers \"whenever you tap\" something for mana and produces mana, that triggered mana ability won't be affected by Mana Reflection.")
        ruling("2020-08-07", "Mana Reflection doesn't produce any mana itself. Rather, it causes permanents you tap for mana to produce more mana. If the mana ability of that permanent puts any restrictions or riders on the mana it produces, that will apply to all the mana it produces this way.")
        ruling("2020-08-07", "The effects of multiple Mana Reflections are cumulative. For example, if you have two Mana Reflections on the battlefield, you'll get four times the original amount and type of mana. If you have three, you'll get eight times the mana, and so on.")
    }
}
