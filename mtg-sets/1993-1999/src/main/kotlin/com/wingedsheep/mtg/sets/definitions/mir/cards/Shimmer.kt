package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Shimmer = card("Shimmer") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a land type.\n" +
        "Each land of the chosen type has phasing. (It phases in or out before its controller untaps " +
        "during each of their untap steps. While it's phased out, it's treated as though it doesn't exist.)"

    replacementEffect(EntersWithChoice(ChoiceType.LAND_TYPE))

    staticAbility {
        ability = GrantKeyword(Keyword.PHASING, GroupFilter(GameObjectFilter.Land, chosenSubtypeKey = "chosenLandType"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "David A. Cherry"
        flavorText = "To buy unseen land, pay in unseen coin.\n—Suq'Ata maxim"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c892daa-57fe-4712-b64a-6099d531bb26.jpg?1783947102"
        ruling("2004-10-04", "Can affect basic or non-basic types, but it must be for a specific type. The chosen type must be an existing land type. See the glossary of the comprehensive rulebook for more details on existing land types.")
    }
}
