package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity

val Belonging = card("Belonging") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental Incarnation"
    power = 6
    toughness = 6
    oracleText = "When this creature enters, create three 1/1 colorless Shapeshifter creature tokens with " +
        "changeling. (They're every creature type.)\n" +
        "Encore {6}{W}{W} ({6}{W}{W}, Exile this card from your graveyard: For each opponent, create a " +
        "token copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 3,
            creatureTypes = setOf("Shapeshifter"),
            keywords = setOf(Keyword.CHANGELING),
            imageUri = "https://cards.scryfall.io/normal/front/c/2/c2963ce1-f9d8-437a-9489-e0913a8b8d26.jpg?1783904328"
        )
    }

    encore("{6}{W}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Danny Schwartz"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a930c3f1-9c59-4627-829a-3cefb87ae2f4.jpg?1783904607"
        ruling("2025-11-17", "Encore is an activated ability that functions from the graveyard. \"Encore [cost]\" means \"[Cost], Exile this card from your graveyard: For each opponent, create a token that's a copy of this card that attacks that opponent this turn if able. The tokens gain haste. Sacrifice them at the beginning of the next end step. Activate only as a sorcery.\"")
        ruling("2025-11-17", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2025-11-17", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2025-11-17", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2025-11-17", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2025-11-17", "Each token must attack the appropriate player if able.")
        ruling("2025-11-17", "Exiling the card with encore is a cost to activate the encore ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2025-11-17", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
