package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

val TalesOfTheAncestors = card("Tales of the Ancestors") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player with fewer cards in hand than the player with the most cards in hand draws cards " +
        "equal to the difference.\n" +
        "Foretell {1}{U} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    keywordAbility(KeywordAbility.foretell("{1}{U}"))

    spell {
        val hand = DynamicAmounts.cardsInYourHand()
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(DynamicAmounts.greatestAmongPlayers(hand) - hand))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c286a74c-3714-4190-8322-84b161debe39.jpg?1783928338"
        ruling("2021-02-05", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you’re taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2021-02-05", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player’s turn. In most cases, if you foretell a card that isn’t an instant (or doesn’t have flash), you’ll have to wait until your next turn to cast it.")
        ruling("2021-02-05", "If you’re casting a foretold card from exile for its foretell cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
    }
}
