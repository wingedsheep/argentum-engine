package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AnZerrinRuins = card("An-Zerrin Ruins") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "Creatures of the chosen type don't untap during their controllers' untap steps."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter.ChosenSubtypeCreatures())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Dennis Detwiller"
        flavorText = "\"The An-Zerrins have served me well, ever since I first killed them.\"\n—Baron Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f905d57-2f52-4179-8041-2667b1fb1baa.jpg?1783947286"
    }
}
