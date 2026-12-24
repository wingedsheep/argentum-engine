package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MysteriosMirage = card("Mysterio's Mirage") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, if you discarded a card this turn, create a 3/3 blue Illusion " +
        "Villain creature token."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouDiscardedACardThisTurn
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Illusion", "Villain"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/f/6/f67d6b6d-c57e-431f-ae80-a9658d628827.jpg?1783905184"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "630"
        artist = "Rimas Valeikis"
        flavorText = "\"I do not need to control reality when I can manipulate your perception of it. You see what I want you to see.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5628e8b-7df6-4c9e-9ddc-57f124b38470.jpg?1783903070"
    }
}
