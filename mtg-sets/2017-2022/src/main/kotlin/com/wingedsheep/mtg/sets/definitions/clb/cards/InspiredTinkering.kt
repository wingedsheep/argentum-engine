package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val InspiredTinkering = card("Inspired Tinkering") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top three cards of your library. Until the end of your next turn, you may play those " +
        "cards.\n" +
        "Create three Treasure tokens. (They're artifacts with \"{T}, Sacrifice this token: Add one mana of " +
        "any color.\")"

    spell {
        effect = Patterns.Exile.impulse(3, MayPlayExpiry.UntilEndOfNextTurn) then Effects.CreateTreasure(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "183"
        artist = "Craig J Spearing"
        flavorText = "\"What do you mean 'Does it work?' What an insulting question.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1e6b1d3-1ac2-4f20-997e-25c93f1f7897.jpg?1783922736"
        ruling("2022-06-10", "You must pay all costs and follow all timing rules for cards played this way. For example, you may play a land exiled this way only during your main phase and only if you haven't played a land yet this turn.")
    }
}
