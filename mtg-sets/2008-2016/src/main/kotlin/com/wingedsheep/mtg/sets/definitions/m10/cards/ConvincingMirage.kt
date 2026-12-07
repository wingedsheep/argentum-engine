package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.SetEnchantedLandTypeFromChosen
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Convincing Mirage
 * {1}{U}
 * Enchantment — Aura
 * Enchant land
 * As this Aura enters, choose a basic land type.
 * Enchanted land is the chosen type.
 */
val ConvincingMirage = card("Convincing Mirage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\nAs this Aura enters, choose a basic land type.\nEnchanted land is the chosen type."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    replacementEffect(EntersWithChoice(ChoiceType.BASIC_LAND_TYPE))

    staticAbility {
        ability = SetEnchantedLandTypeFromChosen
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Ryan Pancoast"
        flavorText = "\"Where are we? You must learn to ask more useful questions than that.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb757102-4636-46ae-b202-c2095aeb187c.jpg?1783942394"
        ruling(
            "2009-10-01",
            "The affected land loses its existing land types and any abilities printed on it. It becomes the " +
                "chosen basic land type and now has the ability to tap to add one mana of the appropriate color. " +
                "Convincing Mirage's ability doesn't change the affected land's name or whether it's legendary or basic."
        )
    }
}
