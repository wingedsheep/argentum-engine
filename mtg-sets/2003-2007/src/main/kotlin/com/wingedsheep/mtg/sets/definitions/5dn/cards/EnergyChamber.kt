package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EnergyChamber = card("Energy Chamber") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, choose one —\n" +
        "• Put a +1/+1 counter on target artifact creature.\n" +
        "• Put a charge counter on target noncreature artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Modal(
            modes = listOf(
                mode("Put a +1/+1 counter on target artifact creature") {
                    val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
                },
                mode("Put a charge counter on target noncreature artifact") {
                    val artifact = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
                    effect = Effects.AddCounters(CounterType.CHARGE, 1, artifact)
                }
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e6a6ad6-77a5-4dec-922f-1cd6780c8671.jpg?1783944383"
    }
}
