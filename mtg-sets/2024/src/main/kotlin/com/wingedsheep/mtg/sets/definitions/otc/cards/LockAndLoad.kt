package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val LockAndLoad = card("Lock and Load") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw a card, then draw a card for each other instant and sorcery spell you've cast this turn.\n" +
        "Plot {3}{U} (You may pay {3}{U} and exile this card from your hand. Cast it as a sorcery on a " +
        "later turn without paying its mana cost. Plot only as a sorcery.)"

    spell {
        effect = Effects.DrawCards(1) then
            Effects.DrawCards(DynamicAmounts.spellsCastThisTurn(filter = GameObjectFilter.InstantOrSorcery, excludeSelf = true))
    }

    keywordAbility(KeywordAbility.plot("{3}{U}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Anastasia Ovchinnikova"
        flavorText = "\"Always bring a little extra thunder.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a35de4b-5d98-4034-acc9-f38dc8c8f7d6.jpg?1783911968"
        ruling("2024-04-12", "Plot abilities are written “Plot [cost],” which means “Any time you have priority during your main phase while the stack is empty, you may pay [cost] and exile this card from your hand. It becomes plotted.”")
        ruling("2024-04-12", "If you’re casting a plotted card from exile without paying its mana cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the plotted card has any mandatory additional costs, those must still be paid to cast the spell.")
        ruling("2024-04-12", "Exiling a card using its plot ability is a special action. Once you announce you’re taking that action, no other player can respond by trying to remove that card from your hand.")
        ruling("2024-04-12", "You can’t cast a plotted card on the same turn it became plotted. On any future turn, you may cast that card from exile without paying its mana cost during your main phase while the stack is empty.")
        ruling("2024-04-12", "Lock and Load will count any other instant and sorcery spells you’ve cast this turn. It doesn’t matter if the other spells resolved, didn’t resolve, were countered, or are still on the stack.")
        ruling("2024-04-12", "If a plotted card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
