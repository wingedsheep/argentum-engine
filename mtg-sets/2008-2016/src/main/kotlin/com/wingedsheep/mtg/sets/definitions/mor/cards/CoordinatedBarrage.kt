package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Coordinated Barrage — Morningtide #7 (canonical / only printing).
 * {W} · Instant
 *
 * Choose a creature type. Coordinated Barrage deals damage to target attacking or blocking creature
 * equal to the number of permanents you control of the chosen type.
 *
 * The creature is targeted on cast; the type is chosen on resolution (ruling), and the damage counts
 * every *permanent* you control of that type (kindred permanents and changelings included) — the
 * Distant Melody / Pact of the Serpent shape.
 */
val CoordinatedBarrage = card("Coordinated Barrage") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose a creature type. Coordinated Barrage deals damage to target attacking or blocking " +
        "creature equal to the number of permanents you control of the chosen type."

    spell {
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.Pipeline {
            val chosenType = chooseOption(OptionType.CREATURE_TYPE)
            run(
                Effects.DealDamage(
                    DynamicAmounts.battlefield(
                        Player.You,
                        GameObjectFilter.Permanent.withSubtypeFromVariable(chosenType)
                    ).count(),
                    t
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d0b26b0-cc31-458b-8a92-aa3392d0ca0f.jpg?1783942807"
        ruling(
            "2008-04-01",
            "Note that this spell counts the number of permanents you control of the chosen type, not just " +
                "the number of creatures you control. It will also take your kindred permanents of the " +
                "chosen type into account."
        )
        ruling(
            "2008-04-01",
            "You choose a target for this spell as you cast it, but you don't choose a creature type until " +
                "the spell resolves."
        )
        ruling(
            "2008-04-01",
            "Spells and abilities that prevent damage or regenerate the targeted creature must be cast or " +
                "activated before the creature type is chosen."
        )
    }
}
