package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EngineeredPlague = card("Engineered Plague") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "All creatures of the chosen type get -1/-1."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = ModifyStats(-1, -1, GroupFilter.ChosenSubtypeCreatures())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Michael Sutfin"
        flavorText = "\"The admixture of bitterwort in the viral brew has produced most favorable results.\"\n—Phyrexian progress notes"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27e158d5-efb2-4f90-8898-60ede98f7d29.jpg?1783946242"
    }
}
