package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KneelBeforeMyLegions = card("Kneel Before My Legions") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose one —\n• Create a 4/4 colorless Scarecrow artifact creature token with vigilance.\n• Creatures you control get +3/+3 and gain vigilance and trample until end of turn."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Modal(
            modes = listOf(
                mode("Create a 4/4 Scarecrow artifact creature token with vigilance") {
                    effect = Effects.CreateToken(
                        power = 4,
                        toughness = 4,
                        creatureTypes = setOf("Scarecrow"),
                        artifactToken = true,
                        keywords = setOf(Keyword.VIGILANCE)
                    )
                },
                mode("Creatures you control get +3/+3 and gain vigilance and trample until end of turn") {
                    effect = Effects.ForEachInGroup(
                        GroupFilter.AllCreaturesYouControl,
                        Effects.ModifyStats(3, 3, EffectTarget.IterationEntity) then
                            Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity) then
                            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity)
                    )
                }
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "339"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/3060197a-ec7f-40fe-b361-1f49c173a22f.jpg?1783909547"
        ruling("2024-09-20", "The second mode affects only creatures you control at the time it resolves. Creatures you begin to control later in the turn won't get +3/+3, vigilance, or trample.")
    }
}
