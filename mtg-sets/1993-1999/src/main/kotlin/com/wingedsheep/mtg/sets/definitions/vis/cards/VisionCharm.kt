package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VisionCharm = card("Vision Charm") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target player mills four cards.\n" +
        "• Choose a land type and a basic land type. Each land of the first chosen type becomes the second " +
        "chosen type until end of turn.\n" +
        "• Target artifact phases out. (While it's phased out, it's treated as though it doesn't exist. It " +
        "phases in before its controller untaps during their next untap step.)"

    spell {
        modal(chooseCount = 1) {
            mode("Target player mills four cards") {
                val player = target(Targets.Player)
                effect = Patterns.Library.mill(4, player)
            }
            mode("Change all lands of one land type to a basic land type until end of turn") {
                effect = Effects.Pipeline {
                    val original = chooseOption(OptionType.LAND_TYPE)
                    val replacement = chooseOption(OptionType.BASIC_LAND_TYPE)
                    val lands = gather(CardSource.BattlefieldMatching(
                        filter = GameObjectFilter.Land.withSubtypeFromVariable(original)
                    ))
                    run(Effects.ForEachInCollection(
                        lands, Effects.SetLandType(EffectTarget.IterationEntity, fromChosen = replacement)
                    ))
                }
            }
            mode("Target artifact phases out") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.PhaseOut(artifact)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Greg Spalenka"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78b384d3-3adf-493a-8b89-bfe68fd1c3e2.jpg?1783946996"
        ruling("2004-10-04", "All lands changed are changed to the same type.")
    }
}
