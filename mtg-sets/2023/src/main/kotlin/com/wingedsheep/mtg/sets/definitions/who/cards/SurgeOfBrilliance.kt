package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SurgeOfBrilliance = card("Surge of Brilliance") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Paradox — Draw a card for each spell you've cast this turn from anywhere other than your hand.\n" +
        "Foretell {1}{U} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    keywordAbility(KeywordAbility.foretell("{1}{U}"))

    spell {
        effect = Effects.DrawCards(DynamicAmounts.spellsCastThisTurn() - DynamicAmounts.spellsCastThisTurn(fromZone = Zone.HAND))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Alice Xia Zhang"
        flavorText = "\"They may have superior numbers, but we have superior minds.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0001c639-8bd0-426f-89cb-4ca61f3cc054.jpg?1783914665"
        ruling("2023-10-13", "A triggered ability that triggers when a spell is cast from anywhere other than your hand, such as that of The Thirteenth Doctor, functions only on the battlefield, so it doesn't trigger when you cast that spell from a zone other than your hand.")
        ruling("2023-10-13", "If a spell or ability allows you to copy a spell on the stack but doesn't specify that the spell is cast, that spell wasn't cast and won't be counted by paradox abilities. However, if a spell or ability allows you to cast a copy of a spell, that spell will be counted for paradox abilities.")
        ruling("2023-10-13", "If you cast Surge of Brilliance from exile, it counts itself when counting the number of spells cast from anywhere other than your hand.")
        ruling("2023-10-13", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn.")
        ruling("2023-10-13", "An instant or sorcery that counts how many spells you've cast from anywhere other than your hand, such as Surge of Brilliance, counts itself if it was cast from a zone other than your hand.")
        ruling("2023-10-13", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2023-10-13", "Paradox abilities count any spells cast from zones other than your hand. These are usually spells cast from exile, the graveyard, or the command zone. They also count spells cast from outside the game, such as spells cast with Wish or Garth One-Eye's ability.")
    }
}
