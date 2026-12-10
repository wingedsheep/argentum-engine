package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Elemental Mastery
 * {3}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has "{T}: Create X 1/1 red Elemental creature tokens with haste, where X is
 * this creature's power. Exile them at the beginning of the next end step."
 *
 * Burning Anger's grant shape: the granted ability's source is the enchanted creature, so
 * `sourcePower()` reads that creature at resolution (last known information if it has left).
 * The tokens are Lightning Coils' `exileAtStep = Step.END` tokens with a dynamic count.
 */
val ElementalMastery = card("Elemental Mastery") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: Create X 1/1 red Elemental creature tokens with haste, where X is " +
        "this creature's power. Exile them at the beginning of the next end step.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.CreateToken(
                    count = DynamicAmounts.sourcePower(),
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.RED),
                    creatureTypes = setOf("Elemental"),
                    keywords = setOf(Keyword.HASTE),
                    exileAtStep = Step.END,
                    imageUri = "https://cards.scryfall.io/normal/front/9/4/94c14f3d-1578-426b-b64b-07c7e88ab572.jpg?1783942699",
                )
                description = "{T}: Create X 1/1 red Elemental creature tokens with haste, where X is this " +
                    "creature's power. Exile them at the beginning of the next end step."
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91705d63-8aae-47c2-a880-1b07c6d33bde.jpg?1783942749"
        ruling("2008-05-01", "The enchanted creature's power is checked at the time the ability resolves. If the enchanted creature has left the battlefield by then, its last known information is used.")
        ruling("2008-05-01", "The tokens will be exiled in the End step even if Elemental Mastery or the enchanted creature has left the battlefield by then.")
        ruling("2008-05-01", "If the ability is activated after the current turn's End step has begun, the tokens won't be exiled until the next turn's End step.")
    }
}
