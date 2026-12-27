package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IllusionaryTerrain = card("Illusionary Terrain") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "As this enchantment enters, choose two basic land types.\n" +
        "Basic lands of the first chosen type are the second chosen type."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    val types = Subtype.ALL_BASIC_LAND_TYPES
    val pairs = types.flatMap { from -> types.filter { it != from }.map { from to it } }
    replacementEffect(EntersWithChoice(
        choiceType = ChoiceType.MODE,
        modeOptions = pairs.map { (from, to) -> ModeOption("$from-$to", "$from → $to") }
    ))

    pairs.forEach { (from, to) ->
        staticAbility {
            condition = SourceChosenModeIs("$from-$to")
            ability = SetLandTypesForGroup(
                filter = GroupFilter(GameObjectFilter.BasicLand.withSubtype(from, fixedWord = true)),
                landTypes = setOf(to),
                fixedWord = true
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Rob Alexander"
        flavorText = "\"The drawing of maps is fruitless in the west near the ice walls; the very earth is formless.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/691f4a1b-4706-41aa-82da-ae920739f036.jpg?1783947514"
        ruling("2006-10-15", "Will not add or remove the supertype snow to or from a land.")
    }
}
