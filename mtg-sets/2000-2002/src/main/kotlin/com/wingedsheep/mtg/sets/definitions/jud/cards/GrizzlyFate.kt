package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val GrizzlyFate = card("Grizzly Fate") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create two 2/2 green Bear creature tokens.\n" +
        "Threshold — Create four 2/2 green Bear creature tokens instead if there are seven or more cards in your graveyard.\n" +
        "Flashback {5}{G}{G} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        fun bears(count: Int) = Effects.CreateToken(
            power = 2, toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Bear"),
            count = count,
        )
        effect = Effects.If(Conditions.CardsInGraveyardAtLeast(7), bears(4), bears(2))
    }

    keywordAbility(KeywordAbility.flashback("{5}{G}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92d23432-6181-44c3-8d36-d7632a8a329f.jpg"
        ruling("2013-04-15", "Count graveyard cards as Grizzly Fate resolves, while the spell is still on the stack.")
    }
}
