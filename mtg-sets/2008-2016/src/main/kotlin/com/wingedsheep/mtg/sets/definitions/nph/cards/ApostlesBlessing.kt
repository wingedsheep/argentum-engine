package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Apostle's Blessing
 * {1}{W/P}
 * Instant
 * ({W/P} can be paid with either {W} or 2 life.)
 * Target artifact or creature you control gains protection from artifacts or from the color of
 * your choice until end of turn.
 *
 * Same shape as Razor Barrier: not modal, so the "artifacts or a color" pick is made on
 * resolution via [Effects.ChooseAction], with the colour branch nesting `ChooseColorThen`.
 */
val ApostlesBlessing = card("Apostle's Blessing") {
    manaCost = "{1}{W/P}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "({W/P} can be paid with either {W} or 2 life.)\n" +
        "Target artifact or creature you control gains protection from artifacts or from the color " +
        "of your choice until end of turn."

    spell {
        val permanent = target(TargetFilter.CreatureOrArtifact.youControl())
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice(
                    label = "Protection from artifacts",
                    effect = Effects.GrantProtectionFromCardType(CardType.ARTIFACT, permanent)
                ),
                EffectChoice(
                    label = "Protection from the color of your choice",
                    effect = Effects.ChooseColorThen(
                        Effects.GrantProtectionFromChosenColor(permanent)
                    )
                )
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Brad Rigney"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f7c3571-925d-486e-80dd-bac47aa48283.jpg?1783941328"
    }
}
