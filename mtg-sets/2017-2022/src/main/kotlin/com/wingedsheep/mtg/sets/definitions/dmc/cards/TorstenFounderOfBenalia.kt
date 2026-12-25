package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val TorstenFounderOfBenalia = card("Torsten, Founder of Benalia") {
    manaCost = "{5}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Soldier"
    power = 7
    toughness = 7
    oracleText = "When Torsten enters, reveal the top seven cards of your library. Put any number of creature " +
        "and/or land cards from among them into your hand and the rest on the bottom of your library in a " +
        "random order.\n" +
        "When Torsten dies, create seven 1/1 white Soldier creature tokens."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(7), revealed = true)
            val (chosen, rest) = chooseAnyNumberSplit(
                from = cards,
                filter = GameObjectFilter.Creature or GameObjectFilter.Land,
                showAllCards = true,
                prompt = "Choose cards to put into your hand",
                selectedLabel = "Put into your hand",
                remainderLabel = "Put on the bottom"
            )
            toHand(chosen)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 7,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/8/c/8c4b0257-2ca5-4015-9d63-d7cf6e87ab9d.jpg?1783921132"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "47"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/0783b426-a527-42c1-9271-be28b229e1c6.jpg?1783921458"
    }
}
