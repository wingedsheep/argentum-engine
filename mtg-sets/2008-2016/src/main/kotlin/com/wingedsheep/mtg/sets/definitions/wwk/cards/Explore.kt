package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Explore {1}{G}
 * Sorcery
 *
 * You may play an additional land this turn.
 * Draw a card.
 */
val Explore = card("Explore") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You may play an additional land this turn.\nDraw a card."

    spell {
        effect = Effects.PlayAdditionalLands(count = 1) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "John Avon"
        flavorText = "An explorer's reward is a view of tomorrow's possibilities."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8f81e8a-e309-4bac-81de-326756cd8901.jpg?1783942046"
        ruling(
            "2017-03-14",
            "The effects of multiple Explores in the same turn are cumulative. They're also cumulative " +
                "with other effects that let you play additional lands.",
        )
        ruling(
            "2017-03-14",
            "Explore's effect allows you to play an additional land during your main phase. " +
                "Doing so follows the normal timing rules for playing lands. You don't get to play a " +
                "land as Explore resolves; Explore fully resolves first and you draw a card.",
        )
        ruling(
            "2017-03-14",
            "If you somehow manage to cast Explore when it's not your turn, you'll draw a card when it " +
                "resolves, but you won't be able to play a land that turn.",
        )
    }
}
