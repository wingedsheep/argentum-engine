package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RevealFirstDrawEachTurn
import com.wingedsheep.sdk.scripting.events.Recipient

val InquisitorEisenhorn = card("Inquisitor Eisenhorn") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Inquisitor"
    power = 2
    toughness = 3
    oracleText = "You may reveal the first card you draw each turn as you draw it. Whenever you reveal an instant " +
        "or sorcery card this way, create Cherubael, a legendary 4/4 black Demon creature token with flying.\n" +
        "Whenever Inquisitor Eisenhorn deals combat damage to a player, investigate that many times. " +
        "(Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    staticAbility {
        ability = RevealFirstDrawEachTurn(optional = true)
    }

    triggeredAbility {
        trigger = Triggers.you.revealsFirstDraw(GameObjectFilter.InstantOrSorcery)
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Demon"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FLYING),
            legendary = true, name = "Cherubael",
            imageUri = "https://cards.scryfall.io/normal/front/0/6/065e30fe-03e5-4558-8f41-42992b07712e.jpg?1783920663"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Investigate(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127★"
        artist = "Jake Murray"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9780ef78-4177-4e19-81d1-a69b8f2dad3d.jpg?1783920846"
        ruling("2022-10-07", "It's important to reveal the first card you draw each turn (or choose not to reveal it) before it is mixed with the other cards in your hand. You look at the card as you draw it before choosing whether to reveal it.")
        ruling("2022-10-07", "If the card leaves your hand before Inquisitor Eisenhorn's triggered ability resolves, you'll still create a Cherubael token.")
        ruling("2022-10-07", "You don't have to reveal a drawn card if you don't wish to create a Cherubael token.")
        ruling("2022-10-07", "Multiple card draws are always treated as a sequence of individual card draws. For example, if you haven't drawn any cards yet during a turn and cast a spell that instructs you to draw three cards, you'll draw them one at a time. Only the first card drawn this way may be revealed with Inquisitor Eisenhorn's ability.")
        ruling("2022-10-07", "If you reveal a card this way, it remains revealed until Inquisitor Eisenhorn's triggered ability finishes resolving.")
        ruling("2022-10-07", "You can reveal an instant or sorcery card this way on any turn to create a token, not just your own, if it's the first card you've drawn that turn.")
        ruling("2022-10-07", "If an effect puts a card into your hand without using the word \"draw,\" the card wasn't drawn.")
    }
}
