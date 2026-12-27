package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ShiftingSky = card("Shifting Sky") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a color.\n" +
        "All nonland permanents are the chosen color."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    for (color in Color.entries) {
        staticAbility {
            condition = Conditions.CastChoiceIs(ChoiceSlot.COLOR, color.name)
            ability = SetColors(setOf(color), GroupFilter(GameObjectFilter.NonlandPermanent), fixedColor = true)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Jerry Tiritilli"
        flavorText = "Master the sky and you rule everything beneath it.\n—Metathran saying"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/1071726d-48f0-46d6-802b-dd9589489580.jpg?1783945624"
    }
}
