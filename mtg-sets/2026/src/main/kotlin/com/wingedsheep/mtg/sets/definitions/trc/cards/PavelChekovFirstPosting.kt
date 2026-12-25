package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val PavelChekovFirstPosting = card("Pavel Chekov, First Posting") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Pilot"
    power = 1
    toughness = 4
    oracleText = "If you would draw a card, you may instead choose land or nonland and reveal cards from the top of " +
        "your library until you reveal a card of the chosen kind. Put that card into your hand and put all " +
        "other cards revealed this way on the bottom of your library in a random order."

    replacementEffect(
        ReplaceDrawWith(
            optional = true,
            replacementEffect = Effects.ChooseAction(listOf(
                EffectChoice("Land", Patterns.Library.revealUntilMatchToHand(GameObjectFilter.Land, restOrder = CardOrder.Random)),
                EffectChoice("Nonland", Patterns.Library.revealUntilMatchToHand(GameObjectFilter.Nonland, restOrder = CardOrder.Random))
            ))
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4015cb79-b698-4f3b-85b7-083cc4ab1e3c.jpg?1793281273"
        ruling("2026-10-07", "If an effect would cause you to draw multiple cards while you control Pavel Chekov, each individual draw may be replaced by Pavel Chekov's effect. For each of those draws, you can choose whether or not to apply the replacement effect, and you'll choose land or nonland for each draw you replace. You don't have to make the same choices for every draw.")
        ruling("2026-10-07", "If your library is empty, you can still choose to replace card draws with Pavel Chekov's effect. You won't put any cards into your hand, but you won't draw a card and thus won't lose the game for drawing a card while your library is empty.")
        ruling("2026-10-07", "If no card of the chosen type is found in your library, you don't get a card. You'll just randomize your library after revealing each of the cards in it.")
    }
}
