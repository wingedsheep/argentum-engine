package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val TrainOfThought = card("Train of Thought") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Replicate {1}{U} (When you cast this spell, copy it for each time you paid its replicate cost.)\n" +
        "Draw a card."

    keywordAbility(KeywordAbility.replicate("{1}{U}"))

    spell {
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Matt Thompson"
        flavorText = "\"But then . . . oh, but . . . which means . . . which would lead to . . . exactly!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e98f5890-a494-4609-acae-f9e9bacd991d.jpg"
    }
}
