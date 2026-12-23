package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs

val RootsOfLife = card("Roots of Life") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose Island or Swamp.\n" +
        "Whenever a land of the chosen type an opponent controls becomes tapped, you gain 1 life."

    val types = listOf("Island", "Swamp")
    replacementEffect(EntersWithChoice(
        choiceType = ChoiceType.MODE,
        modeOptions = types.map { ModeOption(id = it, label = it) }
    ))

    types.forEach { type ->
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Land.withSubtype(type).opponentControls()).becomesTapped()
            triggerRestriction = SourceChosenModeIs(type)
            effect = Effects.GainLife(1)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "237"
        artist = "Tony Roberts"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26724a51-87dd-4159-b012-71598e4cf5eb.jpg?1783947061"
        ruling("2004-10-04", "It affects all opponents in a multiplayer game.")
    }
}
