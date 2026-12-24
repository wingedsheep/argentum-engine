package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ManifoldInsights = card("Manifold Insights") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Reveal the top ten cards of your library. Starting with the next opponent in turn order, each " +
        "opponent chooses a different nonland card from among them. Put the chosen cards into your hand " +
        "and the rest on the bottom of your library in a random order."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(10), revealed = true)
            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            val chosen = forEachPlayerAccumulating(Player.EachStartingWithNextOpponent) { previous ->
                val choosing = Conditions.PlayerIs(Player.You, opponents.asPlayers)
                chooseExactly(
                    DynamicAmounts.conditional(choosing, 1, 0), exclude(revealed, previous),
                    filter = GameObjectFilter.Nonland, prompt = "Choose a nonland card for the caster's hand",
                )
            }
            toHand(chosen)
            toLibraryBottom(exclude(revealed, chosen), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Tommy Arnold"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae9b2617-4910-4bde-b07f-dff2ac1f19d6.jpg?1796730355"
        ruling("2016-11-08", "If there aren’t enough nonland cards for each opponent to choose one, all of the nonland cards are put into your hand.")
        ruling("2016-11-08", "Once the top ten cards of your library are revealed, no player may take any other actions until Manifold Insights has been completely resolved.")
        ruling("2016-11-08", "After Manifold Insights resolves, if it’s your turn, you may play one of the cards if it’s legal to do so before any other player can take any action.")
    }
}
