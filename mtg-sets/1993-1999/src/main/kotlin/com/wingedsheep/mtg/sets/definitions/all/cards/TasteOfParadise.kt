package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

val TasteOfParadise = card("Taste of Paradise") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, you may pay {1}{G} any number of times.\n" +
        "You gain 3 life plus an additional 3 life for each additional {1}{G} you paid."

    keywordAbility(KeywordAbility.OptionalAdditionalCost(
        manaCost = ManaCost.parse("{1}{G}"),
        multi = true,
        displayPrefix = "Additional cost",
        declaredSlot = ChoiceSlot.ADDITIONAL_COST_PAID
    ))

    spell {
        effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.ADDITIONAL_COST_PAID) * 3 + 3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100a"
        artist = "Lawrence Snelly"
        flavorText = "\"Any who drink of Freyalise's bounty drink the mead of rebirth.\"\n—Kaysa, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9248694-88fa-4fe1-9902-f03a41100cd6.jpg?1783947169"
    }
}
