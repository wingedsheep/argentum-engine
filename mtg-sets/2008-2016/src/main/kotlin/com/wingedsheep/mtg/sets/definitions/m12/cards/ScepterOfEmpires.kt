package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Scepter of Empires
 * {3}
 * Artifact
 * {T}: This artifact deals 1 damage to target player or planeswalker. It deals 3 damage instead
 * if you control artifacts named Crown of Empires and Throne of Empires.
 *
 * Same shape as Throne of Empires: an [Effects.If] over two name-filtered `YouControl` checks,
 * evaluated on resolution (2011-09-22 ruling).
 */
val ScepterOfEmpires = card("Scepter of Empires") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: This artifact deals 1 damage to target player or planeswalker. It deals 3 damage " +
        "instead if you control artifacts named Crown of Empires and Throne of Empires."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.If(
            condition = Conditions.All(
                Conditions.YouControl(GameObjectFilter.Artifact.named("Crown of Empires")),
                Conditions.YouControl(GameObjectFilter.Artifact.named("Throne of Empires"))
            ),
            then = Effects.DealDamage(3, t),
            otherwise = Effects.DealDamage(1, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "216"
        artist = "John Avon"
        flavorText = "\"With this scepter, smite your enemies.\"\n—Scepter inscription"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54f1aaef-94cc-45ab-99c9-8ffdcf331a7b.jpg?1783941049"
        ruling("2011-09-22", "Whether or not you control the correct artifacts is determined when the ability resolves.")
        ruling("2011-09-22", "If any of the named cards stops being an artifact, it won't be considered by these abilities.")
    }
}
