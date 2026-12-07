package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardOrder

/**
 * Sages of the Anima
 * {3}{G}{U}
 * Creature — Elf Wizard
 * 3/4
 * If you would draw a card, instead reveal the top three cards of your library. Put all creature
 * cards revealed this way into your hand and the rest on the bottom of your library in any order.
 *
 * A mandatory per-draw replacement (Underrealm Lich's shape) whose effect is Beast Hunt's
 * reveal-three-and-keep-every-creature pipeline, bottoming the rest in the controller's chosen order.
 */
val SagesOfTheAnima = card("Sages of the Anima") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Elf Wizard"
    power = 3
    toughness = 4
    oracleText = "If you would draw a card, instead reveal the top three cards of your library. Put all " +
        "creature cards revealed this way into your hand and the rest on the bottom of your library in any order."

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Patterns.Library.revealTopPutAllMatchingToHand(
                count = 3,
                filter = GameObjectFilter.Creature,
                restOrder = CardOrder.ControllerChooses,
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Kev Walker"
        flavorText = "Godtrackers found new pantheons of beast-gods beyond Naya's borders."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f98a21af-cd1a-4438-a4c2-0c92ad92efef.jpg?1783942419"
        ruling(
            "2009-05-01",
            "If an effect would cause you to draw multiple cards, each individual draw is replaced by Sages " +
                "of the Anima's effect. Process the draws one at a time."
        )
        ruling("2009-05-01", "If there are fewer than three cards in your library, you'll reveal all of them.")
        ruling(
            "2009-05-01",
            "This effect is mandatory. Even if there are no more creature cards in your library, you have to " +
                "do this instead of drawing a card."
        )
        ruling(
            "2009-05-01",
            "If two or more replacement effects would apply to a card-drawing event, the player who's drawing " +
                "the card chooses what order to apply them. It's possible that after applying one of them, the " +
                "others will no longer be applicable because the player would no longer draw a card."
        )
    }
}
