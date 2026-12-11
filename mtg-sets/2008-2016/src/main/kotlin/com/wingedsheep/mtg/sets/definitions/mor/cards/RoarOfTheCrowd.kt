package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Roar of the Crowd — Morningtide #100 (canonical / only printing).
 * {3}{R} · Sorcery
 *
 * Choose a creature type. Roar of the Crowd deals damage to any target equal to the number of
 * permanents you control of the chosen type.
 *
 * Coordinated Barrage's shape with "any target": the target is chosen on cast, the type on
 * resolution, and every *permanent* you control of that type counts (kindred permanents and
 * changelings included).
 */
val RoarOfTheCrowd = card("Roar of the Crowd") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose a creature type. Roar of the Crowd deals damage to any target equal to the number " +
        "of permanents you control of the chosen type."

    spell {
        val t = target(Targets.Any)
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
        collectorNumber = "100"
        artist = "Dave Dorman"
        flavorText = "One voice is but a pebble to the rest of the world. A thousand voices at once is an avalanche."
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4b0e072-c51a-4e97-a089-8e5b540355aa.jpg?1783942784"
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
