package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity

val Evermind = card("Evermind") {
    manaCost = ""
    colorIdentity = "U"
    colorIndicator = "U"
    typeLine = "Instant — Arcane"
    oracleText = "(Nonexistent mana costs can't be paid.)\n" +
        "Draw a card.\n" +
        "Splice onto Arcane {1}{U} (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice("{1}{U}")

    spell {
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Matt Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/0186a93c-000a-4b8f-983d-e1471185dc1f.jpg?1783944164"
        ruling("2006-10-15", "Evermind has no mana cost, which means it can't normally be cast as a spell. You could, however, cast it via some alternate means, like with Sunforger or Kaho, Minamo Historian.")
        ruling("2013-06-07", "Although originally printed with a characteristic-defining ability that defined its color, this card now has a color indicator. This color indicator can't be affected by text-changing effects (such as the one created by Crystal Spray), although color-changing effects can still overwrite it.")
        ruling("2024-02-02", "A card with no mana cost can't be cast normally; you'll need a way to cast it for an alternative cost or without paying its mana cost, such as by suspending it.")
        ruling("2024-02-02", "If a card with no mana cost is given an alternative cost equal to its mana cost (by Snapcaster Mage, for example), that cost cannot be paid and the card cannot be cast this way.")
    }
}
