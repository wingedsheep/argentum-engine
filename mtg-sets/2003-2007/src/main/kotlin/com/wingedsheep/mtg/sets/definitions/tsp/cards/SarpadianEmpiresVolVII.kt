package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs

private class SarpadianPeople(val color: Color, val type: String, val tokenImageUri: String? = null) {
    val id = type.lowercase()
    val label = "${color.name.lowercase()} $type"
}

/**
 * Sarpadian Empires, Vol. VII
 * {3}
 * Artifact — Book
 *
 * As this artifact enters, choose white Citizen, blue Camarid, black Thrull, red Goblin, or green
 * Saproling.
 * {3}, {T}: Create a 1/1 creature token of the chosen color and type.
 *
 * The single printed ability is written once per option, and only the chosen option's copy can be
 * activated. The token is therefore settled on activation, so it is still made when the artifact
 * leaves the battlefield (and forgets its choice) before the ability resolves.
 */
val SarpadianEmpiresVolVII = card("Sarpadian Empires, Vol. VII") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "As this artifact enters, choose white Citizen, blue Camarid, black Thrull, red Goblin, " +
        "or green Saproling.\n" +
        "{3}, {T}: Create a 1/1 creature token of the chosen color and type."

    val peoples = listOf(
        SarpadianPeople(Color.WHITE, "Citizen"),
        SarpadianPeople(Color.BLUE, "Camarid"),
        SarpadianPeople(
            Color.BLACK,
            "Thrull",
            tokenImageUri = "https://cards.scryfall.io/normal/front/d/c/dc5604c5-4fff-4bb6-bf6d-69027e4eeb21.jpg?1783915255"
        ),
        SarpadianPeople(Color.RED, "Goblin"),
        SarpadianPeople(Color.GREEN, "Saproling"),
    )

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = peoples.map { ModeOption(id = it.id, label = it.label) }
        )
    )

    for (people in peoples) {
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
            restrictions = listOf(ActivationRestriction.OnlyIfCondition(SourceChosenModeIs(people.id)))
            effect = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(people.color),
                creatureTypes = setOf(people.type),
                imageUri = people.tokenImageUri
            )
            description = "{3}, {T}: Create a 1/1 ${people.label} creature token."
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "263"
        artist = "Doug Chaffee"
        flavorText = "The past still lives within its pages, waiting for its time to come again."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b37a6cf7-f239-4bca-b4c3-a48932ef56b5.jpg?1783943197"
    }
}
