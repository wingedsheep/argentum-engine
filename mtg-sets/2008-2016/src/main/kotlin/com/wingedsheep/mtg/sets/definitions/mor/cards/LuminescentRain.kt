package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Luminescent Rain — Morningtide #129 (canonical / only printing).
 * {2}{G} · Instant
 *
 * Choose a creature type. You gain 2 life for each permanent you control of that type.
 *
 * The type is chosen on resolution, then the life gain counts every *permanent* you control of that
 * type (kindred permanents and changelings included, per the 2008-04-01 ruling) — Distant Melody's
 * shape with a life payoff.
 */
val LuminescentRain = card("Luminescent Rain") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose a creature type. You gain 2 life for each permanent you control of that type."

    spell {
        effect = Effects.Pipeline {
            val chosenType = chooseOption(OptionType.CREATURE_TYPE)
            run(
                Effects.GainLife(
                    DynamicAmounts.battlefield(
                        Player.You,
                        GameObjectFilter.Permanent.withSubtypeFromVariable(chosenType)
                    ).count() * 2
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "John Avon"
        flavorText = "Storms in Lorwyn don't patter on village rooftops, but rather drench the clachan in " +
            "rays of amber light."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f9903cc-350c-44cf-9c0b-5df7922ed766.jpg?1783942777"
        ruling(
            "2008-04-01",
            "Note that this spell counts the number of permanents you control of the chosen type, not just " +
                "the number of creatures you control. It will also take your kindred permanents of the " +
                "chosen type into account."
        )
    }
}
