package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Jackal Familiar
 * {R}
 * Creature — Jackal
 * 2/2
 * This creature can't attack or block alone.
 *
 * Same shape as Loyal Pegasus: the co-attacker restriction plus the co-blocker restriction, both with
 * the bare [GameObjectFilter.Creature] filter.
 */
val JackalFamiliar = card("Jackal Familiar") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Jackal"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack or block alone."

    staticAbility {
        ability = CantAttackUnlessCoAttacker(coAttackerFilter = GameObjectFilter.Creature)
    }

    staticAbility {
        ability = CantBlockUnlessCoBlocker(coBlockerFilter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"Let the gray-hairs keep their ravens and drakes. My familiar will be a reflection of me: " +
            "bloodthirsty, with a predator's instinct.\"\n—Taivang, barbarian warlord"
        imageUri =
            "https://cards.scryfall.io/normal/front/0/a/0a47a2dc-f7f2-4103-9ebe-8cd8b83915ae.jpg?1783942372"
        ruling(
            "2009-10-01",
            "Once Jackal Familiar has been legally declared as an attacking or blocking creature, how many other " +
                "creatures it's attacking or blocking with no longer matters.",
        )
    }
}
