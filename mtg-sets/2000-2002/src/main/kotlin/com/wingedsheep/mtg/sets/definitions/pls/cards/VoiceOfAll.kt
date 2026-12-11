package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Voice of All
 * {2}{W}{W}
 * Creature — Angel
 * 2/2
 * Flying
 * As this creature enters, choose a color.
 * This creature has protection from the chosen color.
 */
val VoiceOfAll = card("Voice of All") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 2
    toughness = 2
    oracleText = "Flying\nAs this creature enters, choose a color.\nThis creature has protection from the chosen color."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(filter = GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75f37536-db3d-4726-9e45-b9108247d0e6.jpg?1783945627"
    }
}
