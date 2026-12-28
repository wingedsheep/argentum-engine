package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HauntedHouse = card("Haunted House") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Return target creature card from your graveyard to the battlefield. It gains haste. Exile it at the beginning of your next end step."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline {
            val returned = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ForEachInCollection(
                collection = returned,
                effect = Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent) then
                    Effects.CreateDelayedTrigger(
                        step = Step.END,
                        fireOnPlayer = EffectTarget.Controller,
                        effect = Effects.Exile(EffectTarget.IterationEntity)
                    )
            ))
        }
    }

    metadata {
        attractionFaces = mapOf(
            "217a" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/0/f/0f8d4551-3adc-4ce4-bcea-1a555208de8b.jpg?1783920499"),
            "217b" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/5/a/5a651c53-b345-482b-b732-f0a5098068c3.jpg?1783920500"),
        )
        rarity = Rarity.RARE
        collectorNumber = "217a"
        artist = "Dmitry Burmak"
        flavorText = "To build Sorin's Haunted Mansion, every detail of Markov Manor was painstakingly recreated, from the floating laser ghosts to the robot space gargoyles."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f8d4551-3adc-4ce4-bcea-1a555208de8b.jpg?1783920499"
    }
}
