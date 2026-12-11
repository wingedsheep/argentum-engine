package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Pack's Disdain — Morningtide #73 (canonical / only printing).
 * {1}{B} · Instant
 *
 * Choose a creature type. Target creature gets -1/-1 until end of turn for each permanent of the
 * chosen type you control.
 *
 * The creature is targeted on cast; the type is chosen on resolution (ruling). The count covers every
 * *permanent* you control of that type (kindred permanents and changelings included) and is locked in
 * as the spell resolves — the Coordinated Barrage shape feeding Irradiate's negated -N/-N.
 */
val PacksDisdain = card("Pack's Disdain") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose a creature type. Target creature gets -1/-1 until end of turn for each permanent " +
        "of the chosen type you control."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val chosenType = chooseOption(OptionType.CREATURE_TYPE)
            val shrink = -DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Permanent.withSubtypeFromVariable(chosenType)
            ).count()
            run(Effects.ModifyStats(shrink, shrink, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Pete Venters"
        flavorText = "Like the sun to a flower, the adoring gaze of the tribe is sustenance to an elf. " +
            "To be shunned is to wither."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79713cf7-2715-44cc-9f15-4c809b82efb6.jpg?1783942791"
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
    }
}
