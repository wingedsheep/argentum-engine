package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

private const val SOLDIER_TOKEN_IMAGE =
    "https://cards.scryfall.io/normal/front/7/c/7c2a26d0-2687-41f6-99b9-6ed4e5e8a5e4.jpg?1783941037"

/**
 * Throne of Empires
 * {4}
 * Artifact
 * {1}, {T}: Create a 1/1 white Soldier creature token. Create five of those tokens instead if you
 * control artifacts named Crown of Empires and Scepter of Empires.
 *
 * The Urza's-lands shape: an [Effects.If] over [Conditions.All] of two `YouControl` checks on
 * artifacts filtered by name, evaluated as the ability resolves (per the 2011-09-22 ruling).
 */
val ThroneOfEmpires = card("Throne of Empires") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Create a 1/1 white Soldier creature token. Create five of those tokens " +
        "instead if you control artifacts named Crown of Empires and Scepter of Empires."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.If(
            condition = Conditions.All(
                Conditions.YouControl(GameObjectFilter.Artifact.named("Crown of Empires")),
                Conditions.YouControl(GameObjectFilter.Artifact.named("Scepter of Empires"))
            ),
            then = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Soldier"),
                count = 5,
                imageUri = SOLDIER_TOKEN_IMAGE
            ),
            otherwise = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Soldier"),
                imageUri = SOLDIER_TOKEN_IMAGE
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "221"
        artist = "John Avon"
        flavorText = "\"With this throne, unite your nation.\"\n—Throne inscription"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87352716-4cf6-4b2f-bb0a-b7aafae64478.jpg?1783941046"
        ruling("2011-09-22", "Whether or not you control the correct artifacts is determined when the ability resolves.")
        ruling("2011-09-22", "If any of the named cards stops being an artifact, it won't be considered by these abilities.")
    }
}
