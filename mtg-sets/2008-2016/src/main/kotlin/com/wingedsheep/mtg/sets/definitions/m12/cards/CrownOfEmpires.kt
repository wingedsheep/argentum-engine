package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crown of Empires
 * {2}
 * Artifact
 * {3}, {T}: Tap target creature. Gain control of that creature instead if you control artifacts
 * named Scepter of Empires and Throne of Empires.
 *
 * Same shape as Throne of Empires: an [Effects.If] over two name-filtered `YouControl` checks,
 * evaluated on resolution. "Instead" replaces the tap entirely (2011-09-22 ruling), so the
 * assembled branch only gains control — permanently, as the text sets no duration.
 */
val CrownOfEmpires = card("Crown of Empires") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Tap target creature. Gain control of that creature instead if you control " +
        "artifacts named Scepter of Empires and Throne of Empires."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.All(
                Conditions.YouControl(GameObjectFilter.Artifact.named("Scepter of Empires")),
                Conditions.YouControl(GameObjectFilter.Artifact.named("Throne of Empires"))
            ),
            then = Effects.GainControl(creature, Duration.Permanent),
            otherwise = Effects.Tap(creature)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "203"
        artist = "John Avon"
        flavorText = "\"With this crown, assert your authority.\"\n—Crown inscription"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4e36991-7b9f-4cc7-8da2-55b8baf19d70.jpg?1783941052"
        ruling("2011-09-22", "Whether or not you control the correct artifacts is determined when the ability resolves.")
        ruling("2011-09-22", "If any of the named cards stops being an artifact, it won't be considered by these abilities.")
        ruling("2011-09-22", "If you control artifacts named Scepter of Empires and Throne of Empires, the targeted creature won't be tapped. You'll just gain control of it.")
    }
}
